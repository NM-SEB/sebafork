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
    public static final int kLeftLeaderId = 4;
    public static final int kLeftFollowerId = 22;
    public static final int kRightLeaderId = 3;
    public static final int kRightFollowerId = 8;
    public static final double kMaxSpeed = 0.8;

    // === autonomo simple: avanzar derecho y parar ===
    public static final double kAutoSpeed = -0.3;     // 30% de potencia
    public static final double kAutoSeconds = 2.0;   // cuanto tiempo avanza (segundos)
  }

  // ==== mecanismos ====
  // brazo (antes elevador): motor -> cadena -> brazo que gira
  // Angulos en GRADOS. 0 grados = brazo ABAJO del todo (donde descansa al prender el robot).
  public static class ArmConstants{
    public static final int kArmId = 14;

    // ==== PENDIENTE: reduccion total ====
    // Vueltas del motor por 1 vuelta completa del brazo.
    // = reduccion de la caja (ej. 25:1 -> 25) * (dientes catarina grande / dientes catarina chica)
    // Mientras sea 1.0 el brazo casi no se mueve (los limites quedan muy cortos), asi que es seguro.
    public static final double kGearRatio = 559.44;              // PENDIENTE
    public static final double kGradosPorVueltaMotor = 360.0 / kGearRatio;

    public static final boolean kInvertido = false;           // si al subir baja, cambiar a true
    public static final int kCurrentLimitAmps = 30;           // bajo, para proteger cadena y engranes

    // ==== LIMITES (lo que evita que se barra la cadena) ====
    // El SPARK MAX no deja que el brazo pase de aqui, aunque el codigo se lo pida.
    // Ponerlos unos grados ANTES del tope fisico.
    public static final double kMinGrados = 0.0;
    public static final double kMaxGrados = 115.0;            // PENDIENTE: medir el tope de arriba y restarle ~5

    // ==== LOS 3 NIVELES ====
    public static final double kNivelAbajoGrados = 0.0;
    public static final double kNivelMitadGrados = 90.0;      // PENDIENTE
    public static final double kNivelArribaGrados = 100.0;     // PENDIENTE (menor o igual a kMaxGrados)

    // ==== PID + gravedad (en volts) ====
    public static final double kP = 0.05;                     // PENDIENTE: volts por grado de error, empezar bajo
    public static final double kD = 0.0;
    // Volts para sostener el brazo cuando esta horizontal. Subir poco a poco (0.1, 0.2...)
    // hasta que el brazo horizontal no se caiga ni suba solo.
    public static final double kG = 0.0;                      // PENDIENTE
    // Angulo (medido desde abajo) en el que el brazo queda horizontal. La gravedad pesa mas ahi.
    public static final double kGradosHorizontal = 90.0;      // PENDIENTE
    public static final double kMaxVolts = 4.0;               // 4 de 12 V: lento y seguro para empezar
    public static final double kToleranciaGrados = 3.0;       // que tan cerca cuenta como "ya llego"

    // ==== MODO CALIBRACION ====
    // true = la cruceta NO cambia de nivel; el stick izquierdo del control 2 mueve el brazo a mano (lento)
    // para medir angulos. Los limites siguen activos salvo que kLimitesEnCalibracion = false.
    public static final boolean kModoCalibracion = false;
    public static final boolean kLimitesEnCalibracion = true;
    public static final double kVelocidadCalibracion = 0.2;   // 20% maximo con el stick
  }

  // garra
  public static class GripperConstants{
    public static final int kGripperId = 11;

    // ==== PENDIENTE: medidas de la pinza ====
    public static final boolean kInvertido = false;           // si al cerrar abre, cambiar a true
    public static final double kCloseSpeed = 0.2;             // potencia al cerrar
    public static final double kOpenSpeed = 0.2;              // potencia al abrir
    // Al apretar la pieza el motor se frena y la corriente sube: asi sabemos que ya agarro.
    public static final double kGrabCurrentAmps = 15.0;       // PENDIENTE: ajustar viendo "Pinza/corriente"
    public static final double kHoldOutput = 0.05;            // fuerza minima para no soltar la pieza
    public static final double kCloseTimeoutSeconds = 1.5;    // si no detecta la pieza, deja de cerrar
    public static final double kOpenSeconds = 0.6;            // PENDIENTE: cuanto tiempo abre
    public static final int kCurrentLimitAmps = 20;
  }

}
