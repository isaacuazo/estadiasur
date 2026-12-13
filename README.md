# EstadiaSur

Aplicación de escritorio (JavaFX + MySQL) para administrar alojamientos temporales:
cabañas/casas y departamentos asociados a un anfitrión.

## Requisitos
- JDK 21 y Maven
- MySQL o MariaDB (por ejemplo, con XAMPP)

## Puesta en marcha
1. Ejecutar `db/estadiasur.sql` en phpMyAdmin (cambiar la contraseña del usuario `estadiasur_app`).
2. Copiar `src/main/resources/db.properties.example` como `db.properties` y completar la contraseña.
3. Ejecutar la clase `Launcher`.

## Arquitectura
Vista (FXML) -> Controlador -> Repository -> DAO (interfaz) -> implementación MySQL -> base de datos

## Reglas de negocio
- R2: máximo 3 alojamientos por anfitrión.
- R3: máximo 5 alojamientos por tipo sin contar los finalizados.
- El estado avanza en orden: Disponible -> Reservado -> En estadía -> Finalizado.

## Base de datos
El script y el modelo entidad-relación están en la carpeta `db/`.