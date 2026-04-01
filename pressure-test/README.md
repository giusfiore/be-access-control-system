# Pressure Test con Apache JMeter

Questo documento descrive i passaggi per eseguire un pressure test con Apache JMeter tramite linea di comando.

## Prerequisiti

1. **Installare Apache JMeter**

    - Scaricare JMeter dal sito ufficiale: [JMeter Download](https://jmeter.apache.org/download_jmeter.cgi)
    - Estrarre l'archivio in una directory a scelta
    - Aggiungere la directory `bin` di JMeter al `PATH` del sistema (opzionale, ma consigliato)

2. **Spostarsi nella cartella di installazione e aggiungere JMeter al PATH**

    - Aprire un terminale e spostarsi nella cartella in cui è stato installato JMeter:
      ```sh
      cd <PERCORSO_JMETER>
      ```
    - Eseguire il seguente comando per aggiungere la cartella `bin` di JMeter al `PATH` (su Windows):
      ```sh
      setx PATH "%PATH%;%CD%/bin"
      ```
    - Su Linux/macOS:
      ```sh
      export PATH="$PATH:$(pwd)/bin"
      ```
    - Riavviare il terminale per applicare le modifiche.

3. **Verificare l'installazione**

    - Eseguire il comando:
      ```sh
      jmeter -v
      ```
    - Se l'installazione è corretta, verrà mostrata la versione di JMeter

## Esecuzione del Test

Per avviare il test eseguire il seguente comando:

```sh
jmeter -n -t pressure-test.jmx -q ./config/uat.properties -q ./secret/uat-secret.properties -l results.jtl -e -o report
```

### Descrizione dei parametri:

- `-n` → Esegui JMeter in modalità non grafica (headless)
- `-t pressure-test.jmx` → Specifica il test plan da eseguire (`pressure-test.jmx`)
- `-q uat.properties` → Carica il file di proprietà (`uat.properties`) per personalizzare i parametri del test
- `-l results.jtl` → Specifica il file di output in cui verranno salvati i risultati del test
- `-e` → Abilita la generazione del report HTML
- `-o report` → Specifica la directory in cui verrà salvato il report HTML

## Esecuzione in modalità GUI

Per avviare JMeter in modalità grafica con il file di properties:

```sh
jmeter -q ./config/uat.properties -q ./secret/uat-secret.properties
```

## Analisi dei Risultati

1. **Visualizzazione del file di log (`results.jtl`)**

    - Aprire `results.jtl` con un editor di testo o importarlo in JMeter per analizzare i risultati

2. **Visualizzazione del report HTML**

    - Aprire il file `index.html` nella cartella `report` con un browser web per visualizzare il report grafico