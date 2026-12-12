package frc.robot.subsystems;

import com.ctre.phoenix.motorcontrol.InvertType;
import com.ctre.phoenix.motorcontrol.can.WPI_VictorSPX;

import edu.wpi.first.wpilibj.drive.DifferentialDrive;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Constants.DriveConstants;

public class DriveSubsystem extends SubsystemBase{

    // motores de chasis
    //se usa wpi_vistorSPX por que son eso, los CIM no usan sparkmax
    private final WPI_VictorSPX leftLeader = new WPI_VictorSPX(DriveConstants.kLeftLeaderId);
    private final WPI_VictorSPX leftFollower = new WPI_VictorSPX(DriveConstants.kLeftFollowerId);
    private final WPI_VictorSPX rightLeader = new WPI_VictorSPX(DriveConstants.kRightLeaderId);
    private final WPI_VictorSPX rightFollower = new WPI_VictorSPX(DriveConstants.kRightFollowerId);

    //definir los leaders
    private final DifferentialDrive differentialdrive = new DifferentialDrive(leftLeader, rightLeader);

    //constructor
    public DriveSubsystem(){

        // ===== DECLARACION Y ORIENTACION DE LOS MOTORES =====
        // ==== LADO IZQUIERDO ====
        // este lado se invierte para que el robot avance derecho y no gire en su eje
        leftLeader.configFactoryDefault();
        leftLeader.setInverted(false);

        // copia al lider girando igual que el
        leftFollower.configFactoryDefault();
        leftFollower.follow(leftLeader);
        leftFollower.setInverted(InvertType.FollowMaster);

        // ==== LADO DERECHO ====
        // leader, sin invertir
        rightLeader.configFactoryDefault();
        rightLeader.setInverted(true);

        // copia al lider girando igual que el
        rightFollower.configFactoryDefault();
        rightFollower.follow(rightLeader);
        rightFollower.setInverted(InvertType.FollowMaster);

    }

    // los metodos void ejecutan una orden
    public void arcadeDrive(double avanzar, double girar){

        differentialdrive.arcadeDrive(avanzar, girar);

    }

    // igual que arriba pero sin elevar al cuadrado: 0.4 es 40% de verdad (se usa en autonomo)
    public void arcadeDriveDirecto(double avanzar, double girar){

        differentialdrive.arcadeDrive(avanzar, girar, false);

    }

}