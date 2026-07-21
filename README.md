# Práctica 3: RPC Heterogéneo, API Gateway y Orquestación

Este repositorio contiene la implementación de una arquitectura distribuida heterogénea basada en el patrón **API Gateway** con Nginx. El sistema integra un servicio legacy CGI/FastCGI en GNU Bash, un microservicio REST persistente en la Java Virtual Machine (JVM) y un cliente Java resiliente orquestado mediante Docker Compose.

---

## 🏗️ Arquitectura del Sistema

```text
                  ┌────────────────────────┐
                  │ ClienteIntegrador.java │
                  │    (Java HttpClient)   │
                  └───────────┬────────────┘
                              │ HTTP / JSON
                              ▼
                  ┌────────────────────────┐
                  │   Nginx API Gateway    │ (Puerto 8080)
                  └─────┬────────────┬─────┘
                        │            │
         ┌──────────────┘            └──────────────┐
         │ FastCGI (TCP :9000)                      │ Proxy HTTP (TCP :9091)
         ▼                                          ▼
┌──────────────────┐                       ┌──────────────────┐
│   cotizar.cgi    │                       │  ServicioSaldo   │
│   (GNU Bash)     │                       │    (Java JVM)    │
└──────────────────┘                       └──────────────────┘
🛠️ Tecnologías UtilizadasNginx: API Gateway y Proxy Inverso.GNU Bash & FastCGI (fcgiwrap): Backend para el cálculo de conversión de divisas.Java 17 (JVM): Microservicio REST de saldos y cliente integrador de pruebas.Docker & Docker Compose: Contenerización y orquestación multi-contenedor.🚀 Características ClaveComunicación Heterogénea: Interacción transparente entre clientes Java y backends en Shell Script a través de Nginx.Resiliencia en Cliente: ClienteIntegrador.java implementa reintentos con Backoff Exponencial e inyección de encabezados de idempotencia (Idempotency-Key).Caché e Idempotencia: El backend en Bash gestiona una caché de respuestas en /var/tmp/rpc-cache para evitar duplicar procesamiento.Despliegue Contenerizado: Entorno multi-servicio aislado mediante Docker Compose.📌 Endpoints Expuestos (API Gateway)MétodoRuta / URLDescripciónBackendGET/api/v1/cotizar?divisa={USD|EUR}&monto={valor}Cotización de divisas a pesos mexicanos (MXN)FastCGI / BashGET/api/v1/saldoConsulta de saldo e información de cuentaJVM REST Server⚡ Despliegue Rápido con Docker ComposePrerrequisitosDocker EngineDocker ComposeInstruccionesClonar el repositorio:Bashgit clone [https://github.com/JORVIDxD/practica3.git](https://github.com/JORVIDxD/practica3.git)
cd practica3/docker-reto
Levantar los servicios:Bashdocker-compose up -d
Verificar el estado de los contenedores:Bashdocker-compose ps
🧪 Pruebas de API1. Probar el servicio de Cotización (FastCGI + Bash)Bashcurl -i "http://localhost:8080/api/v1/cotizar?divisa=USD&monto=100"
2. Probar el servicio de Saldo (JVM REST)Bashcurl -i "http://localhost:8080/api/v1/saldo"
3. Ejecutar el Cliente Integrador JavaBash# Compilar
javac -d out src/mx/ipn/esimecu/rpc/ClienteIntegrador.java

# Ejecutar
java -cp out mx.ipn.esimecu.rpc.ClienteIntegrador localhost
👨‍💻 AutorJorge — Ingeniería en Computación, ESIME Culhuacán - Instituto Politécnico Nacional
---

### 💡 Pasos para agregarlo a tu repositorio en la terminal:

```bash
# 1. Posicionarte en la carpeta de la práctica
cd ~/rmi-lab

# 2. Crear el archivo README.md pegando el contenido anterior
nano README.md

# 3. Guardar, agregar a git y hacer push
git add README.md
git commit -m "docs: Add README.md with architecture and execution guide"
git push origin main
