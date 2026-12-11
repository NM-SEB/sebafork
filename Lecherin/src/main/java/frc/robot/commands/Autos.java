// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.commands;

import frc.robot.Constants.DriveConstants;
import frc.robot.subsystems.DriveSubsystem;
import edu.wpi.first.wpilibj2.command.Command;

public final class Autos {
  /** Autonomo simple: avanza derecho un rato y se detiene. */
  public static Command avanzarAuto(DriveSubsystem drive) {
    return drive.run(() -> drive.arcadeDriveDirecto(DriveConstants.kAutoSpeed, 0))
        .withTimeout(DriveConstants.kAutoSeconds)
        .andThen(drive.runOnce(() -> drive.arcadeDriveDirecto(0, 0)))
        .withName("AvanzarAuto");
  }

  private Autos() {
    throw new UnsupportedOperationException("This is a utility class!");
  }
}
