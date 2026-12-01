# RutaLimpia en Docker Swarm

## Alcance de esta configuración

`docker-stack.yml` permite desplegar las cuatro APIs y sus bases PostgreSQL como una pila Swarm. `docker-compose.yml` queda para el flujo local de Docker Compose. La pila actual usa imágenes `:local`, desactiva SQS y usa una contraseña de demostración; **no se debe desplegar así en AWS**. Para AWS hay que publicar las imágenes en un registry, configurar una contraseña segura, habilitar SQS con su URL real y comprobar los permisos IAM.

## Despliegue local de demostración

Desde PowerShell, en la carpeta `java`:

```powershell
docker info --format 'Swarm={{.Swarm.LocalNodeState}}'
docker stack config --compose-file .\docker-stack.yml
docker stack deploy --compose-file .\docker-stack.yml rutalimpia
docker stack services rutalimpia
docker stack ps rutalimpia
```

Para demostrar escalamiento y volver al estado inicial:

```powershell
docker service scale rutalimpia_rutas-ms=2
docker service ls --filter name=rutalimpia_rutas-ms
docker service scale rutalimpia_rutas-ms=1
```

Las APIs publican los puertos 8080 a 8083. Las bases de datos no publican puertos al host; los servicios se comunican por la red overlay `rutalimpia` usando los nombres DNS `db-usuarios`, `db-solicitudes`, `db-rutas` y `db-flotas`.

Para detener la pila local:

```powershell
docker stack rm rutalimpia
```

Al quitar la pila, los volúmenes de datos no se eliminan automáticamente.

## Cluster AWS con manager y worker

1. Crea las instancias dentro de la misma VPC y prepara Docker en cada una.
2. En el manager, ejecuta `docker swarm init --advertise-addr <IP_PRIVADA_MANAGER>`.
3. En el manager, ejecuta `docker swarm join-token worker` y usa el comando generado en cada worker. **No guardes el token en GitHub ni en este README.**
4. Permite entre los grupos de seguridad de los nodos únicamente el tráfico interno del cluster: TCP 2377, TCP/UDP 7946 y UDP 4789. No abras esos puertos a `0.0.0.0/0`.
5. Publica las imágenes en Docker Hub, ECR u otro registry accesible desde todos los nodos; establece `IMAGE_PREFIX` y `IMAGE_TAG` al desplegar. Swarm no compila las imágenes de las instrucciones `build` del Compose local.
6. Configura una contraseña segura, la URL de SQS y el rol IAM de las instancias. Para SQS usa `AWS_SQS_ENABLED=true` y `AWS_SQS_QUEUE_URL=<URL_REAL>` cuando el productor de solicitudes esté en la pila.
7. Antes de crear replicas adicionales, verifica que los endpoints son compatibles con múltiples instancias y que la base de datos de cada servicio tiene almacenamiento persistente y respaldos.

Las bases de datos de este archivo están fijadas al manager porque usan volúmenes locales. Si el manager se reemplaza, esos datos no se trasladan automáticamente. Para una demostración en AWS, toma evidencia de nodos `Ready`, servicios `1/1` y el escalamiento `2/2`; luego vuelve a una réplica si quieres reducir consumo.
