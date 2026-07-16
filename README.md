# Golden Raspberry Awards - RESTful API

API RESTful desenvolvida em Java 21, Spring Boot 3 e Gradle. O objetivo desta aplicação é carregar um conjunto de dados (CSV) e disponibilizar uma consulta sobre os maiores e menores intervalos consecutivos de premiação entre produtores.

---

## 🛠 Tecnologias
* **Java 21**
* **Spring Boot 3**
* **H2 Database** (em memória)
* **Gradle**

## 🚀 Como Executar

Para rodar a aplicação localmente, na raiz do projeto, execute:

```bash
./gradlew bootRun
```

A API estará disponível em `http://localhost:8090`.

## 📌 API Endpoint

Para obter o intervalo entre prêmios dos produtores, acesse:

`GET /api/producers/intervals`

### Exemplo de Resposta
```json
{
  "min": [
    {
      "producer": "Joel Silver",
      "interval": 1,
      "previousWin": 1990,
      "followingWin": 1991
    }
  ],
  "max": [
    {
      "producer": "Matthew Vaughn",
      "interval": 13,
      "previousWin": 2002,
      "followingWin": 2015
    }
  ]
}
```

## ✅ Testes

Para executar a suíte de testes automatizados, execute:

```bash
./gradlew test
```