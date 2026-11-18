# Guía de instalación (Windows)

Para dejar el ordenador listo y poder trabajar en VulnFollowUp. Dura unos 15 minutos.

## 1. Programas necesarios

Abre **PowerShell** y ejecuta estos comandos uno a uno (usan `winget`, que viene con Windows 11):

```powershell
winget install --id Git.Git -e
winget install --id EclipseAdoptium.Temurin.25.JDK -e
winget install --id OpenJS.NodeJS.LTS -e
winget install --id GitHub.cli -e
winget install --id JetBrains.IntelliJIDEA.Community -e
```

Cierra y vuelve a abrir PowerShell al terminar. Comprueba las versiones:

```powershell
git --version
java -version      # debe decir 25
node --version     # 20 o superior (recomendado 22 o 24)
```

> Si `java -version` muestra otra versión (por ejemplo la 8), hay otro Java instalado. No pasa nada: IntelliJ y el comando de la sección 4 usan el JDK 25 de forma explícita.

**Maven no hace falta**: el proyecto trae su propio `mvnw`.

Más adelante, para la app Android, hará falta **Android Studio** (no es necesario aún).

## 2. Configurar Git con tu nombre

Los commits saldrán con el nombre que pongas aquí. Usa tu nombre real y el correo de tu cuenta de GitHub:

```powershell
git config --global user.name "Alvaro Esteban"
git config --global user.email "tu-correo@ejemplo.com"
```

## 3. Conseguir el proyecto

1. Andres te invitará al repositorio privado `andress256/vulnfollowup`. Acepta la invitación desde el correo o desde https://github.com/andress256/vulnfollowup.
2. Inicia sesión en GitHub desde el terminal:

   ```powershell
   gh auth login
   ```

   Elige `GitHub.com`, `HTTPS` y `Login with a web browser`. Introduce el código que te muestra en la página que se abre.
3. Clona el repositorio:

   ```powershell
   cd $HOME\Desktop
   git clone https://github.com/andress256/vulnfollowup.git
   cd vulnfollowup
   ```

## 4. Arrancar el backend

Ajusta la ruta del JDK si es distinta (mira `C:\Program Files\Eclipse Adoptium\`):

```powershell
cd backend
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-25.0.5.8-hotspot"
.\mvnw.cmd spring-boot:run
```

La primera vez descarga dependencias y tarda unos minutos. Cuando veas `Started BackendApplication`, la API está en http://localhost:8080. Se crea sola una base de datos local en `backend/data/` (no se sube a Git).

Para pasar las pruebas:

```powershell
.\mvnw.cmd test
```

## 5. Arrancar el cliente Angular

En **otra** ventana de PowerShell, con el backend ya en marcha:

```powershell
cd vulnfollowup\desktop-client
npm install
npm start
```

Abre http://localhost:4200 e inicia sesión con un usuario de prueba (`admin`, `analyst` o `viewer`). Las contraseñas de desarrollo están en `backend/src/main/resources/application.properties`.

## 6. Abrir el proyecto en IntelliJ

1. *File → Open* y elige la carpeta `vulnfollowup/backend`.
2. Si pregunta, confía en el proyecto y deja que cargue Maven.
3. En *File → Project Structure → Project → SDK*, elige el **JDK 25** (si no aparece, *Add SDK → Download JDK → Eclipse Temurin 25*).
4. Para el cliente, abre `vulnfollowup/desktop-client` en VS Code o en otra ventana de IntelliJ.

## 7. Forma de trabajar con Git

Antes de empezar cada día:

```powershell
git pull
```

Al terminar un trabajo:

```powershell
git add .
git commit -m "Describe lo que has hecho"
git push
```

Para no pisaros, avisad por el grupo de qué parte toca cada uno. Una propuesta de reparto: Andres sigue con backend y datos; Alvaro con proveedores TIC (SGE), el cliente o la app Android.

## 8. Si algo falla

| Problema | Solución |
|---|---|
| `java` no es 25 | Usa la variable `JAVA_HOME` del paso 4 en esa ventana |
| El puerto 8080 está ocupado | Cierra el otro programa que lo usa o reinicia el equipo |
| `npm install` falla | Comprueba la versión de Node (`node --version`) |
| El cliente muestra error de conexión | El backend no está arrancado en `localhost:8080` |
| `git push` pide credenciales | Repite `gh auth login` |
