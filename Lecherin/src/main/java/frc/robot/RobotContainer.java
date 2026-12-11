// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot;

import frc.robot.Constants.ElevatorConstants;
import frc.robot.Constants.OperatorConstants;
import frc.robot.commands.Autos;
import frc.robot.subsystems.DriveSubsystem;
import frc.robot.subsystems.ElevatorSubsystem;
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
  private final ElevatorSubsystem m_ElevatorSubsystem = new ElevatorSubsystem();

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
    m_driveSubsystem.setDefaultCommand(
      m_driveSubsystem.run(() -> m_driveSubsystem.arcadeDrive(-m_driverController.getLeftY(),-m_driverController.getRightX()))
    );

    // ===== CONTROL 2: MECANISMOS =====
    // elevador manual con la cruceta (mientras se mantiene)
    m_operatorController.povUp().whileTrue(m_ElevatorSubsystem.subirManualCommand());
    m_operatorController.povDown().whileTrue(m_ElevatorSubsystem.bajarManualCommand());

    // pinza: bumper derecho cierra (agarra), bumper izquierdo abre (suelta)
    m_operatorController.rightBumper().onTrue(m_GripperSubsystem.cerrarCommand());
    m_operatorController.leftBumper().onTrue(m_GripperSubsystem.abrirCommand());

    // alturas fijas: solo cuando ya tengamos medidas (kUsarAlturas = true en Constants)
    if (ElevatorConstants.kUsarAlturas) {
      m_operatorController.a().onTrue(m_ElevatorSubsystem.irAAlturaCommand(ElevatorConstants.kAlturaPisoMeters));
      m_operatorController.b().onTrue(m_ElevatorSubsystem.irAAlturaCommand(ElevatorConstants.kAlturaMediaMeters));
      m_operatorController.y().onTrue(m_ElevatorSubsystem.irAAlturaCommand(ElevatorConstants.kAlturaAltaMeters));
    }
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
