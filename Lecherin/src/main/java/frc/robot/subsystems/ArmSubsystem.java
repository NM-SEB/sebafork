package frc.robot.subsystems;

import com.revrobotics.PersistMode;
import com.revrobotics.RelativeEncoder;
import com.revrobotics.ResetMode;
import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.config.SparkBaseConfig.IdleMode;
import com.revrobotics.spark.config.SparkMaxConfig;

import edu.wpi.first.math.MathUtil;
import edu.wpi.first.math.controller.PIDController;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Constants.ArmConstants;

import java.util.function.DoubleSupplier;

/**
 * Brazo que gira con un motor y una cadena. Tiene 3 niveles: abajo, mitad y arriba.
 *
 * Como funciona:
 *  - El encoder del motor cuenta vueltas; con la reduccion las convertimos a GRADOS del brazo.
 *  - Un PID compara el angulo deseado con el real y empuja el brazo hacia alla.
 *  - "Gravedad" (kG * coseno): un empujon extra que sostiene el peso del brazo.
 *  - Limites de software en el SPARK MAX: nunca pasa de kMaxGrados (protege cadena y engranes).
 *  - El robot se prende con el brazo ABAJO: ese punto es 0 grados.
 */
public class ArmSubsystem extends SubsystemBase{

    private final SparkMax arm = new SparkMax(ArmConstants.kArmId, MotorType.kBrushless);
    // el encoder ya lee en GRADOS del brazo gracias al factor de conversion
    private final RelativeEncoder encoder = arm.getEncoder();

    private final PIDController pid = new PIDController(ArmConstants.kP, 0.0, ArmConstants.kD);

    // 0 = abajo, 1 = mitad, 2 = arriba
    private static final double[] kNiveles = {
        ArmConstants.kNivelAbajoGrados,
        ArmConstants.kNivelMitadGrados,
        ArmConstants.kNivelArribaGrados
    };
    private static final String[] kNombres = {"Abajo", "Mitad", "Arriba"};
    private int nivel = 0;

    public ArmSubsystem(){
        boolean limites = !ArmConstants.kModoCalibracion || ArmConstants.kLimitesEnCalibracion;

        SparkMaxConfig config = new SparkMaxConfig();
        config
            .inverted(ArmConstants.kInvertido)
            .idleMode(IdleMode.kBrake)   // freno: que no se caiga al soltar
            .smartCurrentLimit(ArmConstants.kCurrentLimitAmps);

        // vueltas del motor -> grados del brazo; RPM -> grados por segundo
        config.encoder
            .positionConversionFactor(ArmConstants.kGradosPorVueltaMotor)
            .velocityConversionFactor(1.0); // en 1: el SPARK rechazaba el valor calculado (param 113)

        // LIMITES: el SPARK MAX corta la potencia si el brazo quiere pasar de aqui
        config.softLimit
            .forwardSoftLimit(ArmConstants.kMaxGrados)
            .forwardSoftLimitEnabled(limites)
            .reverseSoftLimit(ArmConstants.kMinGrados)
            .reverseSoftLimitEnabled(limites);

        arm.configure(config, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);

        // REGLA: prender el robot con el brazo ABAJO DEL TODO, aqui se toma como 0 grados
        encoder.setPosition(0);

        pid.setTolerance(ArmConstants.kToleranciaGrados);

        // si nadie mas usa el brazo, se queda sosteniendo el nivel actual
        setDefaultCommand(run(() -> arm.set(0)).withName("BrazoQuieto"));

        SmartDashboard.putData("Brazo/ponerEnCero",
            runOnce(() -> encoder.setPosition(0)).ignoringDisable(true).withName("BrazoPonerEnCero"));
    }

    // ==== lecturas ====
    public double getGrados(){
        return encoder.getPosition();
    }

    public double getVueltasMotor(){
        return getGrados() / ArmConstants.kGradosPorVueltaMotor;
    }

    public boolean enNivel(){
        return Math.abs(getGrados() - kNiveles[nivel]) < ArmConstants.kToleranciaGrados;
    }

    // volts para sostener el peso del brazo: maximo cuando esta horizontal, cero cuando esta vertical
    private double voltsGravedad(){
        double radianes = Math.toRadians(getGrados() - ArmConstants.kGradosHorizontal);
        return ArmConstants.kG * Math.cos(radianes);
    }

    // ==== control ====
    private void irAlNivel(){
        double objetivo = MathUtil.clamp(kNiveles[nivel], ArmConstants.kMinGrados, ArmConstants.kMaxGrados);

        // abajo y ya llego: lo dejamos descansar en vez de empujarlo contra el tope
        if (nivel == 0 && getGrados() < ArmConstants.kNivelAbajoGrados + ArmConstants.kToleranciaGrados) {
            arm.setVoltage(0);
            return;
        }

        double volts = pid.calculate(getGrados(), objetivo) + voltsGravedad();
        arm.setVoltage(MathUtil.clamp(volts, -ArmConstants.kMaxVolts, ArmConstants.kMaxVolts));
    }

    // ==== comandos para la cruceta ====
    public Command subirNivelCommand(){
        return runOnce(() -> nivel = Math.min(nivel + 1, kNiveles.length - 1)).withName("BrazoSubirNivel");
    }

    public Command bajarNivelCommand(){
        return runOnce(() -> nivel = Math.max(nivel - 1, 0)).withName("BrazoBajarNivel");
    }

    // ==== solo para calibrar: mover el brazo con el stick, lento ====
    // manual: mueve el brazo con potencia fija mientras se mantenga el boton; al soltar se para
    public Command moverCommand(double potencia){
        return runEnd(() -> arm.set(potencia), () -> arm.set(0)).withName("BrazoManual");
    }

    public Command manualCommand(DoubleSupplier stick){
        return run(() -> {
            double v = MathUtil.applyDeadband(stick.getAsDouble(), 0.1);
            arm.set(v * ArmConstants.kVelocidadCalibracion);
        }).withName("BrazoManualCalibracion");
    }

    @Override
    public void periodic(){
        SmartDashboard.putString("Brazo/nivel", kNombres[nivel]);
        SmartDashboard.putNumber("Brazo/objetivoGrados", kNiveles[nivel]);
        SmartDashboard.putNumber("Brazo/grados", getGrados());
        SmartDashboard.putBoolean("Brazo/enNivel", enNivel());
        SmartDashboard.putNumber("Brazo/gradosPorSegundo", encoder.getVelocity());
        SmartDashboard.putNumber("Brazo/salida", arm.getAppliedOutput());
        SmartDashboard.putNumber("Brazo/corriente", arm.getOutputCurrent());
        SmartDashboard.putNumber("Brazo/temperatura", arm.getMotorTemperature());
        // ==== para calibrar ====
        // vueltas crudas del motor desde el cero: sirven para sacar la reduccion y los angulos
        SmartDashboard.putNumber("Brazo/calib/vueltasMotor", getVueltasMotor());
        SmartDashboard.putNumber("Brazo/calib/gravedadVolts", voltsGravedad());
    }

}
