package frc.robot.subsystems;

import com.revrobotics.PersistMode;
import com.revrobotics.RelativeEncoder;
import com.revrobotics.ResetMode;
import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.config.SparkBaseConfig.IdleMode;
import com.revrobotics.spark.config.SparkMaxConfig;

import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.Timer;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Constants.GripperConstants;

public class GripperSubsystem extends SubsystemBase{

    // pinza que se desliza, motor directo (sin reduccion)
    private final SparkMax gripper = new SparkMax(GripperConstants.kGripperId, MotorType.kBrushless);
    private final RelativeEncoder gripperEncoder = gripper.getEncoder();

    private final Timer timer = new Timer();
    private boolean tienePieza = false;

    public GripperSubsystem(){
        SparkMaxConfig config = new SparkMaxConfig();
        config
            .inverted(GripperConstants.kInvertido)
            .idleMode(IdleMode.kBrake)
            .smartCurrentLimit(GripperConstants.kCurrentLimitAmps); // bajo, para no quemar el motor al apretar
        // Si el SPARK rechaza la config, el robot YA NO se cae: avisa en el Driver Station
        try {
            gripper.configure(config, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);
        } catch (Throwable e) {
            DriverStation.reportError("PINZA (SPARK " + GripperConstants.kGripperId + "): fallo la config -> " + e, e.getStackTrace());
        }

        // si nadie la usa, la pinza no se mueve
        setDefaultCommand(run(() -> gripper.set(0)).withName("PinzaQuieta"));
    }

    private double getCorriente(){
        return gripper.getOutputCurrent();
    }

    // Cierra hasta que la corriente sube (ya apreto la pieza) o se acaba el tiempo,
    // y despues se queda apretando poquito para no soltarla. Sigue asi hasta que se abra.
    public Command cerrarCommand(){
        return Commands.sequence(
            runOnce(() -> { tienePieza = false; timer.restart(); }),
            run(() -> gripper.set(GripperConstants.kCloseSpeed))
                // se ignoran los primeros 0.25 s porque al arrancar el motor siempre hay un pico de corriente
                .until(() -> timer.hasElapsed(0.25) && getCorriente() > GripperConstants.kGrabCurrentAmps)
                .withTimeout(GripperConstants.kCloseTimeoutSeconds),
            runOnce(() -> tienePieza = getCorriente() > GripperConstants.kGrabCurrentAmps),
            run(() -> gripper.set(GripperConstants.kHoldOutput))
        ).withName("CerrarPinza");
    }

    // Abre por un tiempo fijo (mientras no tengamos medidas) y se detiene
    public Command abrirCommand(){
        return Commands.sequence(
            runOnce(() -> tienePieza = false),
            run(() -> gripper.set(-GripperConstants.kOpenSpeed)).withTimeout(GripperConstants.kOpenSeconds),
            runOnce(() -> gripper.set(0))
        ).withName("AbrirPinza");
    }

    public boolean tienePieza(){
        return tienePieza;
    }

    @Override
    public void periodic(){
        SmartDashboard.putNumber("Pinza/corriente", getCorriente());
        SmartDashboard.putNumber("Pinza/salida", gripper.getAppliedOutput());
        // vueltas del motor: sirve para sacar despues cuanto tiene que abrir
        SmartDashboard.putNumber("Pinza/vueltasMotor", gripperEncoder.getPosition());
        SmartDashboard.putBoolean("Pinza/tienePieza", tienePieza);
    }

}
