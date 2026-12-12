// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot;

import frc.robot.Constants.ArmConstants;
import frc.robot.Constants.DriveConstants;
import frc.robot.Constants.GripperConstants;
import frc.robot.Constants.OperatorConstants;
import frc.robot.commands.Autos;
import frc.robot.subsystems.DriveSubsystem;
import frc.robot.subsystems.ArmSubsystem;
import frc.robot.subsystems.GripperSubsystem;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.button.CommandXboxController;

/**
 * Aqui se crean los subsistemas, los controles, y se conecta cada boton con su comando.
 */
public class RobotContainer {
  // The robot's subsystems and commands are defined here...
  // ==== si no esta aqui no existe para el robot ====

  //chasis
  private final DriveSubsystem m_driveSubsystem = new DriveSubsystem();

  //mecanismos
  private final GripperSubsystem m_GripperSubsystem = new GripperSubsystem();
  private final ArmSubsystem m_ArmSubsystem = new ArmSubsystem();

  // control 1 (puerto 0): piloto del chasis
  private final CommandXboxController m_driverController =
      new CommandXboxController(OperatorConstants.kDriverControllerPort);

  // control 2 (puerto 1): piloto de los mecanismos
  private final CommandXboxController m_operatorController =
      new CommandXboxController(OperatorConstants.kOperatorControllerPort);

  /** The container for the robot. Contains subsystems, OI devices, and commands. */
  public RobotContainer() {
    // Configure the trigger bindings
    configureBindings();
  }

  private void configureBindings() {

    // ===== CONTROL 1: CHASIS =====
    // stick izquierdo arriba/abajo = avanzar, stick derecho izquierda/derecha = girar
    // kMaxSpeed limita la velocidad maxima del manejo
    m_driveSubsystem.setDefaultCommand(
      m_driveSubsystem.run(() -> m_driveSubsystem.arcadeDrive(
          -m_driverController.getLeftY() * DriveConstants.kMaxSpeed,
          -m_driverController.getRightX() * DriveConstants.kMaxSpeed))
    );

    // ===== CONTROL 2: MECANISMOS =====
    // brazo MANUAL: mantener cruceta arriba = sube, abajo = baja, soltar = para
    // (los limites del SPARK siguen activos)
    m_operatorController.povUp().whileTrue(m_ArmSubsystem.moverCommand(ArmConstants.kVelocidadCalibracion));
    m_operatorController.povDown().whileTrue(m_ArmSubsystem.moverCommand(-ArmConstants.kVelocidadCalibracion));

    // pinza MANUAL: mantener X = cierra, mantener B = abre, soltar = para
    m_operatorController.x().whileTrue(m_GripperSubsystem.moverCommand(GripperConstants.kCloseSpeed));
    m_operatorController.b().whileTrue(m_GripperSubsystem.moverCommand(-GripperConstants.kOpenSpeed));
  }

  /**
   * Use this to pass the autonomous command to the main {@link Robot} class.
   *
   * @return the command to run in autonomous
   */
  public Command getAutonomousCommand() {
    return Autos.avanzarAuto(m_driveSubsystem);
  }
}