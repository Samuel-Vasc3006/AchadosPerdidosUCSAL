# Achados e Perdidos UCSAL

Aplicativo Android desenvolvido em Java para gerenciamento de itens perdidos e encontrados.

## Funcionalidades

- Login
- Cadastro de itens perdidos e encontrados
- SQLite com cadastro, consulta, edição e exclusão
- Pesquisa de itens
- Captura de foto e vídeo
- Permissões de câmera
- Consulta de CEP com ViaCEP
- GPS e localização
- OpenStreetMap
- Busca de endereço com Nominatim
- Marcação de pontos no mapa
- Cálculo de distância com Haversine
- Geração de SQL para PostgreSQL

## Tecnologias

- Java
- Android Studio
- XML
- SQLite
- ViaCEP
- OpenStreetMap / osmdroid
- Nominatim
- PostgreSQL

## Como executar

1. Clone este repositório ou baixe o ZIP.
2. Abra no Android Studio a pasta que contém `settings.gradle.kts`.
3. Aguarde o Gradle Sync.
4. Selecione um emulador Android ou conecte um smartphone.
5. Clique em **Run**.

O projeto utiliza `minSdk 24`.

## Observação

Para utilizar mapa, ViaCEP e Nominatim, o dispositivo precisa estar conectado à internet.
Para testar localização em emulador, configure uma posição no Device Manager / Extended Controls.
