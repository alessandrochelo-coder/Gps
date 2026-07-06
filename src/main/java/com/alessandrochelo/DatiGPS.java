package com.alessandrochelo;

import com.fazecast.jSerialComm.SerialPort;
import com.fazecast.jSerialComm.SerialPortTimeoutException;
import com.fazecast.jSerialComm.SerialPortTimeoutException;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class DatiGPS {

    public DatiGPS()
    {
        
    }
    
    /**
     * Testa la conversione NMEA con dati finti
     */
    public void testConversioneNMEA() {
        System.out.println("\n========== TEST CONVERSIONE NMEA ==========");
        System.out.println("Test con coordinate fittizie:");
        
        // Test 1: Latitudine 48°07.038' N
        double lat1 = convertiInGradiDecimali("4807.038", "N");
        System.out.println("Input: 4807.038, N → Output: " + lat1 + " (atteso: 48.1173)");
        
        // Test 2: Longitudine 011°31.000' E  
        double lon1 = convertiInGradiDecimali("01131.000", "E");
        System.out.println("Input: 01131.000, E → Output: " + lon1 + " (atteso: 11.5167)");
        
        // Test 3: Latitudine con South
        double lat2 = convertiInGradiDecimali("3735.092", "S");
        System.out.println("Input: 3735.092, S → Output: " + lat2 + " (atteso: -37.5849)");
        
        System.out.println("=========================================\n");
    }

    public void riceviDatiGPS()
    {
        // 1. Elenca tutte le porte disponibili
        SerialPort[] ports = SerialPort.getCommPorts();
        
        System.out.println("\n========== PORTE SERIALI DISPONIBILI ==========");
        if (ports.length == 0) {
            System.out.println("❌ ERRORE: Nessuna porta seriale trovata!");
            System.out.println("   Su Raspbian, verifica:");
            System.out.println("   - ls -la /dev/tty* (per vedere le porte)");
            System.out.println("   - groups (per vedere i permessi)");
            System.out.println("   - sudo usermod -a -G dialout $USER (per aggiungere permessi)");
            return;
        }
        
        for (int i = 0; i < ports.length; i++) {
            System.out.println("  [" + i + "] " + ports[i].getSystemPortName() + " - " + ports[i].getPortDescription());
        }
        System.out.println("==============================================\n");

        // 2. Cerca la porta del GPS (preferibilmente una con "GNSS" nella descrizione)
        SerialPort comPort = null;
        int gpsPortIndex = -1;
        
        // Primo tentativo: cerca una porta con "GNSS" o "u-blox" nella descrizione
        for (int i = 0; i < ports.length; i++) {
            String description = ports[i].getPortDescription();
            if (description != null && (description.contains("GNSS") || description.contains("u-blox") || description.contains("GPS"))) {
                comPort = ports[i];
                gpsPortIndex = i;
                System.out.println("✓ GPS rilevato automaticamente: [" + i + "] " + comPort.getSystemPortName() + " - " + description);
                break;
            }
        }
        
        // Se non trova una porta GPS, usa la prima
        if (comPort == null) {
            comPort = ports[0];
            System.out.println("⚠ Nessuna porta GPS rilevata, uso la prima: [0] " + comPort.getSystemPortName());
        }
        
        System.out.println("→ Tentativo connessione a: " + comPort.getSystemPortName());

        // 3. Apri la porta
        if (!comPort.openPort()) {
            System.out.println("❌ Errore: Impossibile aprire la porta: " + comPort.getSystemPortName());
            System.out.println("   Possibili cause:");
            System.out.println("   - Porta già in uso (chiudi PuTTY)");
            System.out.println("   - Permessi insufficienti (su Raspbian: sudo usermod -a -G dialout pi)");
            System.out.println("   - Dispositivo disconnesso");
            return;
        }
        System.out.println("✓ Porta aperta con successo");

        // 4. Configura i parametri (9600 baud standard per GPS)
        comPort.setComPortParameters(460800, 8, SerialPort.ONE_STOP_BIT, SerialPort.NO_PARITY);
        comPort.setComPortTimeouts(SerialPort.TIMEOUT_READ_BLOCKING, 0, 0);
        
        System.out.println("✓ Porta configurata (460800 baud, 8N1)");
        System.out.println("↓ Ricezione dati GPS in corso...\n");
        
        // 5. Lettura diretta dal buffer di input
        StringBuilder buffer = new StringBuilder();
        byte[] readBuffer = new byte[1024];
        
        try {
            long startTime = System.currentTimeMillis();
            long timeout = 30000; // 30 secondi di timeout
            
            while ((System.currentTimeMillis() - startTime) < timeout) {
                int numRead = comPort.readBytes(readBuffer, readBuffer.length);
                
                if (numRead > 0) {
                    String data = new String(readBuffer, 0, numRead, StandardCharsets.UTF_8);
                    buffer.append(data);
                    
                    // Verifica se abbiamo una riga completa (termina con \n)
                    while (buffer.toString().contains("\n")) {
                        int newlineIndex = buffer.indexOf("\n");
                        String linea = buffer.substring(0, newlineIndex).trim();
                        buffer.delete(0, newlineIndex + 1);
                        
                        // Stampa tutto quello che leggiamo (debug)
                        System.out.println("DEBUG: " + linea);
                        
                        // Controlla se è un messaggio RMC valido
                        if ((linea.startsWith("$GPRMC") || linea.startsWith("$GNRMC")) && linea.length() > 10) {
                            String[] token = linea.split(",");
                            
                            System.out.println("  → Token count: " + token.length);
                            for (int i = 0; i < token.length && i < 10; i++) {
                                System.out.println("  → token[" + i + "] = " + token[i]);
                            }
                            
                            if (token.length > 2) {
                                // token[2] = 'A' (valid) o 'V' (invalid)
                                System.out.println("  → Validità: " + token[2]);
                                
                                // Permetti conversione anche con segnale debole (V)
                                if (token.length > 6 && !token[3].isEmpty()) {
                                    String latRaw = token[3];
                                    String latDir = token[4];
                                    String lonRaw = token[5];
                                    String lonDir = token[6];
                                    
                                    System.out.println("  → Latitudine raw: " + latRaw + " " + latDir);
                                    System.out.println("  → Longitudine raw: " + lonRaw + " " + lonDir);
                                    
                                    double latitudine = convertiInGradiDecimali(latRaw, latDir);
                                    double longitudine = convertiInGradiDecimali(lonRaw, lonDir);
                                    
                                    if (token[2].equals("A")) {
                                        System.out.printf("✓ GPS -> Latitudine: %.6f | Longitudine: %.6f%n", latitudine, longitudine);
                                    } else {
                                        System.out.printf("⚠ GPS (segnale debole) -> Latitudine: %.6f | Longitudine: %.6f%n", latitudine, longitudine);
                                    }
                                } else {
                                    System.out.println("⚠ Coordinate non disponibili (segnale: " + token[2] + ")");
                                }
                            }
                        }
                    }
                }
                
                Thread.sleep(100);
            }
            
        } catch(Exception e) {
            System.err.println("Errore di lettura: " + e);
            e.printStackTrace();
        } finally {
            comPort.closePort();
            System.out.println("Porta chiusa.");
        }

    }

    /**
     * Converte le coordinate NMEA (DDMM.MMMM o DDDMM.MMMM) in Gradi Decimali (DD.DDDDDD)
     * Formato: 
     *   Latitudine:  DDMM.MMMM (es. 4807.038 = 48°07.038')
     *   Longitudine: DDDMM.MMMM (es. 01131.000 = 011°31.000')
     */
    private double convertiInGradiDecimali(String rawValue, String direzione) {
        System.out.println("  ↳ convertiInGradiDecimali() chiamato con: rawValue='" + rawValue + "', direzione='" + direzione + "'");
        
        if (rawValue == null || rawValue.isEmpty()) {
            System.out.println("    ❌ Valore NMEA nullo o vuoto!");
            return 0.0;
        }
        
        try {
            // Cerco il punto decimale
            int dotIndex = rawValue.indexOf(".");
            System.out.println("    → dotIndex: " + dotIndex);
            
            if (dotIndex == -1) {
                System.out.println("    ❌ Formato NMEA non valido (manca il punto): " + rawValue);
                return 0.0;
            }
            
            // Parse manuale: DDMM.MMMM
            String gradiMinutiStr = rawValue.substring(0, dotIndex - 2);
            String minutiInteriStr = rawValue.substring(dotIndex - 2, dotIndex);
            String minutiDecimaliStr = rawValue.substring(dotIndex);
            
            System.out.println("    → Parsing: gradiMinutiStr='" + gradiMinutiStr + "' | minutiInteriStr='" + minutiInteriStr + "' | minutiDecimaliStr='" + minutiDecimaliStr + "'");
            
            int gradi = Integer.parseInt(gradiMinutiStr);
            double minuti = Double.parseDouble(minutiInteriStr + minutiDecimaliStr);
            
            System.out.println("    → Gradi: " + gradi + " | Minuti: " + minuti);
            
            // Formula: Gradi Decimali = Gradi + (Minuti / 60)
            double gradiDecimali = gradi + (minuti / 60.0);
            System.out.println("    → Gradi Decimali (prima direzione): " + gradiDecimali);
            
            // Applica direzione (S o W = negativo)
            if (direzione.equals("S") || direzione.equals("W")) {
                gradiDecimali = -gradiDecimali;
                System.out.println("    → Direzione " + direzione + " applicata (negativo)");
            }
            
            System.out.println("    ✓ RISULTATO: " + gradiDecimali);
            return gradiDecimali;
            
        } catch (Exception e) {
            System.out.println("    ❌ Errore nella conversione: " + e.getMessage());
            e.printStackTrace();
            return 0.0;
        }
    }
}
