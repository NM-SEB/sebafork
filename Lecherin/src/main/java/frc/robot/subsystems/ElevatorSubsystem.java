package frc.robot.subsystems;

import com.revrobotics.PersistMode;
import com.revrobotics.RelativeEncoder;
import com.revrobotics.ResetMode;
import com.revrobotics.spark.SparkBase.ControlType;
import com.revrobotics.spark.SparkClosedLoopController;
import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.config.SparkBaseConfig.IdleMode;
import com.revrobotics.spark.config.SparkMaxConfig;

import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Constants.ElevatorConstants;

public class ElevatorSubsystem extends SubsystemBase{

    //motor de el elevador
    private final SparkMax elevator = new SparkMax(ElevatorConstants.kElevatorId, MotorType.kBrushless);

    //se guarda el encoder en una variable
    // OJO: el encoder se deja en VUELTAS DEL MOTOR (sin convertir) para poder sacar la reduccion.
    // La conversion a metros se hace aqui en el codigo con kMetersPerMotorRev.
    private final RelativeEncoder elevatorEncoder = elevator.getEncoder();

    // PID dentro del SPARK MAX, para ir a alturas fijas
    private final SparkClosedLoopController pid = elevator.getClosedLoopController();

    public ElevatorSubsystem(){

        // ==== configuracion del SPARK MAX ====
        SparkMaxConfig config = new SparkMaxConfig();
        config
            .inverted(ElevatorConstants.kInvertido)
            .idleMode(IdleMode.kBrake)   // freno: que no se caiga al soltar
            .smartCurrentLimit(ElevatorConstants.kCurrentLimitAmps);

        // limites de software: el SPARK MAX no deja pasar de estas alturas (en vueltas del motor)
        config.softLimit
            .forwardSoftLimit(metrosAVueltas(ElevatorConstants.kMaxHeightMeters))
            .forwardSoftLimitEnabled(ElevatorConstants.kLimitesActivos)
            .reverseSoftLimit(metrosAVueltas(ElevatorConstants.kMinHeightMeters))
            .reverseSoftLimitEnabled(ElevatorConstants.kLimitesActivos);

        config.closedLoop
            .p(ElevatorConstants.kP)
            .outputRange(-ElevatorConstants.kMaxPidOutput, ElevatorConstants.kMaxPidOutput);

        elevator.configure(config, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);

        // REGLA: prender el robot con el elevador ABAJO DEL TODO, aqui se toma como altura 0
        elevatorEncoder.setPosition(0);

        // si nadie lo esta usando, el elevador se queda quieto
        setDefaultCommand(run(() -> elevator.set(ElevatorConstants.kHoldOutput)).withName("ElevadorQuieto"));

        // ==== telemetria para calibrar ====
        // Escribe aqui (en el dashboard) cuantos metros midieron con cinta que subio el elevador
        SmartDashboard.putNumber("Elevador/calib/distanciaMedidaMetros", 0.0);
        // Boton en el dashboard para volver a poner el encoder en 0 (funciona con el robot deshabilitado)
        SmartDashboard.putData("Elevador/ponerEnCero",
            runOnce(() -> elevatorEncoder.setPosition(0)).ignoringDisable(true).withName("PonerEnCero"));
    }

    // ==== conversiones ====
    private static double metrosAVueltas(double metros){
        return metros / ElevatorConstants.kMetersPerMotorRev;
    }

    public double getVueltasMotor(){
        return elevatorEncoder.getPosition();
    }

    public double getAlturaMetros(){
        return getVueltasMotor() * ElevatorConstants.kMetersPerMotorRev;
    }

    // ==== comandos ====
    // mientras se mantiene el boton sube; al soltar vuelve al comando por defecto
    public Command subirManualCommand(){
        return run(() -> elevator.set(ElevatorConstants.kManualSpeed)).withName("SubirElevador");
    }

    public Command bajarManualCommand(){
        return run(() -> elevator.set(-ElevatorConstants.kManualSpeed)).withName("BajarElevador");
    }

    // va a una altura con el PID y se queda ahi hasta que otro comando use el elevador
    public Command irAAlturaCommand(double metros){
        return run(() -> pid.setSetpoint(metrosAVueltas(metros), ControlType.kPosition))
            .withName("ElevadorA" + metros + "m");
    }

    public boolean llegoA(double metros){
        return Math.abs(getAlturaMetros() - metros) < ElevatorConstants.kToleranciaMeters;
    }

    @Override
    public void periodic(){

        double vueltas = getVueltasMotor();

        //la / hace que automaticamente se ponga en una carpeta llamada elevador
        SmartDashboard.putNumber("Elevador/posicion", getAlturaMetros());
        SmartDashboard.putNumber("Elevador/vueltasMotor", vueltas);
        SmartDashboard.putNumber("Elevador/velocidadRPM", elevatorEncoder.getVelocity());
        SmartDashboard.putNumber("Elevador/salida", elevator.getAppliedOutput());
        SmartDashboard.putNumber("Elevador/corriente", elevator.getOutputCurrent());
        SmartDashboard.putNumber("Elevador/temperatura", elevator.getMotorTemperature());

        // ==== calibracion ====
        // 1) Pon el elevador abajo y presiona "Elevador/ponerEnCero"
        // 2) Subelo con la cruceta, mide con cinta cuanto subio y escribelo en "distanciaMedidaMetros"
        // 3) Lee "metrosPorVuelta" y ponlo en Constants (o "reduccionCalculada" en kGearRatio
        //    si kDrumDiameterMeters ya es el diametro real del tambor)
        double distancia = SmartDashboard.getNumber("Elevador/calib/distanciaMedidaMetros", 0.0);
        if (distancia > 0 && Math.abs(vueltas) > 0.5) {
            SmartDashboard.putNumber("Elevador/calib/metrosPorVuelta", distancia / Math.abs(vueltas));
            SmartDashboard.putNumber("Elevador/calib/reduccionCalculada",
                Math.abs(vueltas) * Math.PI * ElevatorConstants.kDrumDiameterMeters / distancia);
        }
    }

}
