# LINA PROJETO MOBILE

Aplicativo Android para assistência de pratos para pessoas com diabetes, doença celíaca e intolerância à lactose.

## Configuração

### 1. Clonar o repositório
```bash
git clone <url-do-repositorio>
cd LINAPROJETO-MOBILE
```

### 2. Configurar a API Key

1. Copie o arquivo `local.properties.example` para `local.properties`:
   ```bash
   copy local.properties.example local.properties
   ```

2. Obtenha sua chave da API Claude em: https://console.anthropic.com/

3. Edite o arquivo `local.properties` e adicione sua chave:
   ```properties
   CLAUDE_API_KEY=sk-ant-api03-...
   ```

⚠️ **IMPORTANTE**: O arquivo `local.properties` está no `.gitignore` e **nunca** será commitado. Sua chave está segura!

### 3. Abrir no Android Studio

1. Abra o Android Studio
2. Selecione "Open an existing project"
3. Navegue até a pasta do projeto
4. Aguarde o Gradle sincronizar

### 4. Executar o app

1. Conecte um dispositivo Android ou inicie um emulador
2. Clique em "Run" (▶️) no Android Studio

## Segurança

- ✅ A API key é armazenada em `local.properties` (não versionado)
- ✅ A chave é injetada via `BuildConfig` em tempo de compilação
- ✅ Não há chaves expostas no código-fonte
- ✅ Arquivo de exemplo fornecido para outros desenvolvedores
- ✅ Suporte para variáveis de ambiente em CI/CD

### Para Produção

**Opção 1 - GitHub Actions (CI/CD):**
1. Configure o secret `CLAUDE_API_KEY` no GitHub
2. O workflow `.github/workflows/build.yml` faz o build automaticamente

**Opção 2 - Backend Proxy (Recomendado):**
- Crie um backend que chama a API Claude
- O app chama seu backend (sem expor a chave)
- Veja detalhes em `SECURITY.md`

**Opção 3 - Variável de Ambiente:**
```bash
set CLAUDE_API_KEY=sk-ant-api03-...
gradlew assembleRelease
```

📖 **Leia `SECURITY.md` para mais detalhes sobre cada opção**

## Tecnologias

- Android SDK 27+
- Java 11
- OkHttp para requisições HTTP
- Claude API (Anthropic)
