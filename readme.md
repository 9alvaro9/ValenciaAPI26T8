# ValenbiciAPI26T8

Proyecto de acceso a datos de las estaciones de Valenbisi (Valencia) conectado a una base de datos MariaDB alojada en Amazon Web Services (AWS RDS).

## Descripción

Este proyecto muestra en tiempo real la disponibilidad de bicicletas en las estaciones de Valenbisi de Valencia. Los datos se obtienen de la API pública del Geoportal de Valencia y se almacenan en una base de datos MariaDB en la nube (AWS RDS). La aplicación está desarrollada en Java y permite consultar los datos directamente desde la base de datos remota.

## Tecnologías utilizadas

- **Java** — Lenguaje principal de la aplicación
- **JDBC** — Conexión a la base de datos desde Java
- **MariaDB / MySQL** — Motor de base de datos
- **Amazon Web Services (AWS RDS)** — Servidor de base de datos en la nube
- **MySQL Workbench** — Cliente de base de datos para gestión y consultas
- **NetBeans / Eclipse** — IDE de desarrollo
- **MySQL Connector/J** — Driver JDBC para conectar Java con MariaDB

## Configuración de la base de datos (AWS)

La base de datos está alojada en Amazon RDS con las siguientes características:

- **Motor:** MariaDB 10.6
- **Puerto:** 3306
- **Región:** us-east-1
- **Acceso público:** Sí (puerto 3306 abierto en el grupo de seguridad)

> ⚠️ Las credenciales de acceso (host, usuario y contraseña) no se incluyen en este repositorio por seguridad.

## Autor

Alvaro Garcia Moya de 1º DAW — IES Juan de Garay (Valencia)  
Curso 2025-2026