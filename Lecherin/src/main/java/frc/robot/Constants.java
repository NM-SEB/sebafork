// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot;
//AQUI SOLO VAN NUMEROS, LOS IDS DE LAS BUSCAN O OTRAS COSAS, SOLO ESO

/**
 * The Constants class provides a convenient place for teams to hold robot-wide numerical or boolean
 * constants. This class should not be used for any other purpose. All constants should be declared
 * globally (i.e. public static). Do not put anything functional in this class.
 *
 * <p>It is advised to statically import this class (or one of its inner classes) wherever the
 * constants are needed, to reduce verbosity.
 */
public final class Constants {

  //clase de las constantes de el operador
  public static class OperatorConstants {
    public static final int kDriverControllerPort = 0;

  }

  // ==== aqui se asignan los ids de la bus CAN ====
  public static class DriveConstants{
    // === id de los motores CIM ===
    public static final int kLeftLeaderId = 1;
    public static final int kLeftFollowerId = 2;
    public static final int kRightLeaderId = 3;
    public static final int kRightFollowerId = 4;
 
  }
  
  // ==== mecanismos ====
  // elevador
  public static class ElevatorConstants{
    public static final int kElevatorId = 5;
  }

  // garra
  public static class GripperConstants{
    public static final int kGripperId = 6;
  }

}
