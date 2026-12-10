package frc.robot.subsystems;

import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.RelativeEncoder;
import com.revrobotics.spark.SparkMax;

import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Constants.ElevatorConstants;

public class ElevatorSubsystem extends SubsystemBase{

    //motor de el elevador
    private final SparkMax elevator = new SparkMax(ElevatorConstants.kElevatorId, MotorType.kBrushless);

    //se guarda el encoder en una variable
    private final RelativeEncoder elevatorEncoder = elevator.getEncoder();
        
    

    public ElevatorSubsystem(){

    }

    @Override
    public void periodic(){

        //la / hace que automaticamente se ponga en una carpeta llamada elevador
        SmartDashboard.putNumber("Elevador/posicion", elevatorEncoder.getPosition());

    }


}
