.\gradlew.bat bootJar; if ($LASTEXITCODE -ne 0) { exit 1 }
docker build -t calculo-api:local .; if ($LASTEXITCODE -ne 0) { exit 1 }
docker save -o calculo-api.tar calculo-api:local; if ($LASTEXITCODE -ne 0) { exit 1 }
scp calculo-api.tar henrique@192.168.0.129:/home/henrique/; if ($LASTEXITCODE -ne 0) { exit 1 }
Remove-Item calculo-api.tar -Force
ssh -t henrique@192.168.0.129 "su -c 'docker load -i /home/henrique/calculo-api.tar && rm -f /home/henrique/calculo-api.tar && docker rm -f app-servidor 2>/dev/null; docker run -d --name app-servidor --restart unless-stopped -m 900m -p 8080:8080 calculo-api:local && docker image prune -f'"
