import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class CaesarCipher {
    // Alfabeto
    private static final char[] ALPHABET = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ .,!?¡¿'-:".toCharArray();
    private static final int ALPHABET_SIZE = ALPHABET.length;

    // Mapa para búsqueda rápida de posiciones de caracteres
    private static final Map<Character, Integer> CHAR_TO_INDEX = new HashMap<>();

    static {
        // Inicializar el mapa de caracteres a índices
        for (int i = 0; i < ALPHABET.length; i++) {
            CHAR_TO_INDEX.put(ALPHABET[i], i);
        }
    }

    // Método principal para manejar el menú
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        CaesarCipher cipher = new CaesarCipher();

        while (true) {
            System.out.println("\n=== Cifrado César ===");
            System.out.println("1. Cifrar texto");
            System.out.println("2. Descifrar texto con clave");
            System.out.println("3. Descifrar por fuerza bruta");
            System.out.println("4. Descifrar por análisis estadístico");
            System.out.println("0. Salir");
            System.out.print("Seleccione una opción: ");

            int option;
            try {
                option = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Opción no válida. Intente nuevamente.");
                continue;
            }

            switch (option) {
                case 1:
                    handleEncryption(scanner, cipher);
                    break;
                case 2:
                    handleDecryption(scanner, cipher);
                    break;
                case 3:
                    handleBruteForce(scanner, cipher);
                    break;
                case 4:
                    handleStatisticalAnalysis(scanner, cipher);
                    break;
                case 0:
                    System.out.println("Saliendo del programa...");
                    scanner.close();
                    return;
                default:
                    System.out.println("Opción no válida. Intente nuevamente.");
            }
        }
    }

    private static void handleEncryption(Scanner scanner, CaesarCipher cipher) {
        System.out.print("Archivo de entrada: ");
        String inputFile = scanner.nextLine();
        System.out.print("Archivo de salida: ");
        String outputFile = scanner.nextLine();
        System.out.print("Clave de cifrado (número entero): ");

        try {
            int key = Integer.parseInt(scanner.nextLine());
            cipher.encrypt(inputFile, outputFile, key);
            System.out.println("Cifrado completado con éxito.");
        } catch (NumberFormatException e) {
            System.out.println("Clave no válida. Debe ser un número entero.");
        } catch (IOException e) {
            System.out.println("Error al procesar archivos: " + e.getMessage());
        }
    }

    private static void handleDecryption(Scanner scanner, CaesarCipher cipher) {
        System.out.print("Archivo cifrado: ");
        String inputFile = scanner.nextLine();
        System.out.print("Archivo de salida: ");
        String outputFile = scanner.nextLine();
        System.out.print("Clave de cifrado (número entero): ");

        try {
            int key = Integer.parseInt(scanner.nextLine());
            cipher.decrypt(inputFile, outputFile, key);
            System.out.println("Descifrado completado con éxito.");
        } catch (NumberFormatException e) {
            System.out.println("Clave no válida. Debe ser un número entero.");
        } catch (IOException e) {
            System.out.println("Error al procesar archivos: " + e.getMessage());
        }
    }

    private static void handleBruteForce(Scanner scanner, CaesarCipher cipher) {
        System.out.print("Archivo cifrado: ");
        String inputFile = scanner.nextLine();
        System.out.print("Archivo de salida: ");
        String outputFile = scanner.nextLine();
        System.out.print("Archivo de texto representativo (opcional, presione Enter para omitir): ");
        String sampleFile = scanner.nextLine();

        try {
            if (sampleFile.isEmpty()) {
                cipher.bruteForce(inputFile, outputFile, null);
            } else {
                cipher.bruteForce(inputFile, outputFile, sampleFile);
            }
            System.out.println("Descifrado por fuerza bruta completado.");
        } catch (IOException e) {
            System.out.println("Error al procesar archivos: " + e.getMessage());
        }
    }

    private static void handleStatisticalAnalysis(Scanner scanner, CaesarCipher cipher) {
        System.out.print("Archivo cifrado: ");
        String inputFile = scanner.nextLine();
        System.out.print("Archivo de salida: ");
        String outputFile = scanner.nextLine();
        System.out.print("Archivo de texto representativo: ");
        String sampleFile = scanner.nextLine();

        try {
            cipher.statisticalAnalysis(inputFile, outputFile, sampleFile);
            System.out.println("Descifrado por análisis estadístico completado.");
        } catch (IOException e) {
            System.out.println("Error al procesar archivos: " + e.getMessage());
        }
    }

    // Método para cifrar un archivo
    public void encrypt(String inputFile, String outputFile, int key) throws IOException {
        String content = readFile(inputFile);
        String encrypted = processText(content, key);
        writeFile(outputFile, encrypted);
    }

    // Método para descifrar un archivo con una clave conocida
    public void decrypt(String inputFile, String outputFile, int key) throws IOException {
        String content = readFile(inputFile);
        String decrypted = processText(content, -key); // Descifrar es cifrar con la clave negativa
        writeFile(outputFile, decrypted);
    }

    // Método para descifrar por fuerza bruta
    public void bruteForce(String inputFile, String outputFile, String optionalSampleFile) throws IOException {
        String encryptedText = readFile(inputFile);
        String sampleText = optionalSampleFile != null ? readFile(optionalSampleFile) : null;

        int bestKey = 0;
        double bestScore = Double.NEGATIVE_INFINITY;

        // Probar todas las claves posibles
        for (int key = 0; key < ALPHABET_SIZE; key++) {
            String decrypted = processText(encryptedText, -key);
            double score = evaluateDecryption(decrypted, sampleText);

            if (score > bestScore) {
                bestScore = score;
                bestKey = key;
            }
        }

        // Guardar el mejor resultado
        String bestDecrypted = processText(encryptedText, -bestKey);
        writeFile(outputFile, bestDecrypted);
        System.out.println("Clave más probable encontrada: " + bestKey);
    }

    // Método para descifrar por análisis estadístico
    public void statisticalAnalysis(String inputFile, String outputFile, String sampleFile) throws IOException {
        String encryptedText = readFile(inputFile);
        String sampleText = readFile(sampleFile);

        // Calcular frecuencias del texto de muestra
        Map<Character, Double> sampleFrequencies = calculateFrequencies(sampleText);

        int bestKey = 0;
        double bestMatch = Double.POSITIVE_INFINITY;

        // Probar todas las claves posibles
        for (int key = 0; key < ALPHABET_SIZE; key++) {
            String decrypted = processText(encryptedText, -key);
            Map<Character, Double> decryptedFrequencies = calculateFrequencies(decrypted);

            // Calcular diferencia entre frecuencias
            double difference = calculateFrequencyDifference(sampleFrequencies, decryptedFrequencies);

            if (difference < bestMatch) {
                bestMatch = difference;
                bestKey = key;
            }
        }

        // Guardar el mejor resultado
        String bestDecrypted = processText(encryptedText, -bestKey);
        writeFile(outputFile, bestDecrypted);
        System.out.println("Clave más probable encontrada: " + bestKey);
    }

    // Método para procesar texto (cifrar/descifrar)
    private String processText(String text, int shift) {
        StringBuilder result = new StringBuilder();

        for (char c : text.toCharArray()) {
            Integer index = CHAR_TO_INDEX.get(c);
            if (index != null) {
                // Aplicar desplazamiento circular
                int newIndex = (index + shift) % ALPHABET_SIZE;
                if (newIndex < 0) {
                    newIndex += ALPHABET_SIZE;
                }
                result.append(ALPHABET[newIndex]);
            } else {
                // Mantener caracteres no encontrados en el alfabeto
                result.append(c);
            }
        }

        return result.toString();
    }

    // Método para evaluar la calidad del descifrado
    private double evaluateDecryption(String decrypted, String sampleText) {
        if (sampleText != null) {
            // Usar el texto de muestra para comparación
            Map<Character, Double> sampleFreq = calculateFrequencies(sampleText);
            Map<Character, Double> decryptedFreq = calculateFrequencies(decrypted);
            return -calculateFrequencyDifference(sampleFreq, decryptedFreq);
        } else {
            // Métrica simple basada en caracteres comunes y puntuación
            int score = 0;
            for (char c : decrypted.toCharArray()) {
                if (c == ' ' || c == '.' || c == ',' || c == '!' || c == '?') {
                    score++;
                }
            }
            return score;
        }
    }

    // Método para calcular frecuencias de caracteres
    private Map<Character, Double> calculateFrequencies(String text) {
        Map<Character, Integer> counts = new HashMap<>();
        int total = 0;

        for (char c : text.toCharArray()) {
            if (CHAR_TO_INDEX.containsKey(c)) {
                counts.put(c, counts.getOrDefault(c, 0) + 1);
                total++;
            }
        }

        Map<Character, Double> frequencies = new HashMap<>();
        for (Map.Entry<Character, Integer> entry : counts.entrySet()) {
            frequencies.put(entry.getKey(), (double) entry.getValue() / total * 1000);
        }

        return frequencies;
    }

    // Método para calcular diferencia entre frecuencias
    private double calculateFrequencyDifference(Map<Character, Double> freq1, Map<Character, Double> freq2) {
        double difference = 0;

        // Sumar diferencias para caracteres presentes en ambos
        for (char c : freq1.keySet()) {
            if (freq2.containsKey(c)) {
                difference += Math.pow(freq1.get(c) - freq2.get(c), 2);
            }
        }

        return difference;
    }

    // Método manejo de archivos
    private String readFile(String filePath) throws IOException {
        Path path = Paths.get(filePath);
        byte[] bytes = Files.readAllBytes(path);
        return new String(bytes, StandardCharsets.UTF_8);
    }

    private void writeFile(String filePath, String content) throws IOException {
        Path path = Paths.get(filePath);
        Files.write(path, content.getBytes(StandardCharsets.UTF_8));
    }
}
