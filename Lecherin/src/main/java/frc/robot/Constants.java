// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot;
//AQUI SOLO VAN NUMEROS, LOS IDS DE LAS BUSCAN O OTRAS COSAS, SOLO ESO
// Todo lo marcado con PENDIENTE es provisional: hay que cambiarlo cuando tengamos medidas.

public final class Constants {

  //clase de las constantes de el operador
  public static class OperatorConstants {
    // control 1: piloto del chasis
    public static final int kDriverControllerPort = 0;
    // control 2: piloto de los mecanismos (elevador y pinza)
    public static final int kOperatorControllerPort = 1;
  }

  // ==== aqui se asignan los ids de la bus CAN ====
  public static class DriveConstants{
    // === id de los motores CIM ===
    public static final int kLeftLeaderId = 1;
    public static final int kLeftFollowerId = 2;
    public static final int kRightLeaderId = 3;
    public static final int kRightFollowerId = 4;

    // === autonomo simple: avanzar derecho y parar ===
    public static final double kAutoSpeed = 0.3;     // 30% de potencia
    public static final double kAutoSeconds = 2.0;   // cuanto tiempo avanza (segundos)
  }

  // ==== mecanismos ====
  // elevador
  public static class ElevatorConstants{
    public static final int kElevatorId = 5;

    // ==== PENDIENTE: medidas del elevador ====
    // Cuantos metros sube el elevador por cada vuelta del motor.
    // Se puede sacar con la telemetria "Elevador/calib/metrosPorVuelta" (ver ElevatorSubsystem).
    // O calcularla: Math.PI * diametroDelTambor / reduccion
    public static final double kGearRatio = 1.0;              // PENDIENTE: vueltas del motor por 1 vuelta del tambor
    public static final double kDrumDiameterMeters = 0.05;    // PENDIENTE: diametro del tambor o pinon
    public static final double kMetersPerMotorRev = Math.PI * kDrumDiameterMeters / kGearRatio;

    // Limites de altura. Solo se activan cuando kLimitesActivos = true
    // (activalos SOLO despues de poner bien kMetersPerMotorRev).
    public static final boolean kLimitesActivos = false;      // PENDIENTE
    public static final double kMinHeightMeters = 0.0;        // PENDIENTE
    public static final double kMaxHeightMeters = 0.5;        // PENDIENTE

    // Control manual con la cruceta
    public static final double kManualSpeed = 0.3;            // 30% para probar, se puede subir despues
    public static final boolean kInvertido = false;           // si al subir baja, cambiar a true

    // Potencia minima para que el elevador no se caiga solo (gravedad). Empezar en 0 e ir subiendo poco a poco.
    public static final double kHoldOutput = 0.0;             // PENDIENTE

    public static final int kCurrentLimitAmps = 40;

    // Alturas fijas con PID. Solo se activan cuando kUsarAlturas = true.
    public static final boolean kUsarAlturas = false;         // PENDIENTE
    public static final double kP = 0.0;                      // PENDIENTE: ajustar en pruebas, empezar muy bajo
    public static final double kMaxPidOutput = 0.5;           // potencia maxima cuando va a una altura
    public static final double kAlturaPisoMeters = 0.0;       // PENDIENTE
    public static final double kAlturaMediaMeters = 0.25;     // PENDIENTE
    public static final double kAlturaAltaMeters = 0.45;      // PENDIENTE
    public static final double kToleranciaMeters = 0.02;      // que tan cerca cuenta como "ya llego"
  }

  // garra
  public static class GripperConstants{
    public static final int kGripperId = 6;

    // ==== PENDIENTE: medidas de la pinza ====
    public static final boolean kInvertido = false;           // si al cerrar abre, cambiar a true
    public static final double kCloseSpeed = 0.4;             // potencia al cerrar
    public static final double kOpenSpeed = 0.4;              // potencia al abrir
    // Al apretar la pieza el motor se frena y la corriente sube: asi sabemos que ya agarro.
    public static final double kGrabCurrentAmps = 15.0;       // PENDIENTE: ajustar viendo "Pinza/corriente"
    public static final double kHoldOutput = 0.05;            // fuerza minima para no soltar la pieza
    public static final double kCloseTimeoutSeconds = 1.5;    // si no detecta la pieza, deja de cerrar
    public static final double kOpenSeconds = 0.6;            // PENDIENTE: cuanto tiempo abre
    public static final int kCurrentLimitAmps = 20;
  }

}
