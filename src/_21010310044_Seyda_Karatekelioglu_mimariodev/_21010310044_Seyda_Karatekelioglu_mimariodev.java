package _21010310044_Seyda_Karatekelioglu_mimariodev;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class _21010310044_Seyda_Karatekelioglu_mimariodev {

    public static void main(String[] args) {
        ExecutionTranslator translator = new ExecutionTranslator();
        translator.assemble("Program.txt");
    }
}

class ExecutionTranslator {

    private enum OpDefinition {

        AND("AND", 0, true),
        ADD("ADD", 1, true),
        LDA("LDA", 2, true),
        STA("STA", 3, true),
        BUN("BUN", 4, true),
        BSA("BSA", 5, true),
        ISZ("ISZ", 6, true),

        CLA("CLA", 0x7800, false),
        CLE("CLE", 0x7400, false),
        CMA("CMA", 0x7200, false),
        CME("CME", 0x7100, false),
        CIR("CIR", 0x7080, false),
        CIL("CIL", 0x7040, false),
        INC("INC", 0x7020, false),
        SPA("SPA", 0x7010, false),
        SNA("SNA", 0x7008, false),
        SZA("SZA", 0x7004, false),
        SZE("SZE", 0x7002, false),
        HLT("HLT", 0x7001, false),

        INP("INP", 0xF800, false),
        OUT("OUT", 0xF400, false),
        SKI("SKI", 0xF200, false),
        SKO("SKO", 0xF100, false),
        ION("ION", 0xF080, false),
        IOF("IOF", 0xF040, false);

        private final String mnemonic;
        private final int code;
        private final boolean isMemory;
        private static final Map<String, OpDefinition> lookup = new HashMap<>();

        OpDefinition(String mnemonic, int code, boolean isMemory) {
            this.mnemonic = mnemonic;
            this.code = code;
            this.isMemory = isMemory;
        }

        public int getCode() { return code; }
        public boolean isMemoryInstruction() { return isMemory; }

        static {
            for (OpDefinition inst : OpDefinition.values()) {
                lookup.put(inst.mnemonic, inst);
            }
        }

        public static OpDefinition fromMnemonic(String mnemonic) {
            return lookup.get(mnemonic);
        }
    }


    public void assemble(String fileName) {

        System.out.println("Program.txt dosyası okunduseyda.\n");

        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {

            String line;

            while ((line = reader.readLine()) != null) {

                if (line.trim().isEmpty()) continue;

                String[] parts = line.trim().split("\\s+");

                if (parts.length < 2) {
                    System.out.println("HATA: Satır formatı hatalı → " + line);
                    continue;
                }

                String address = parts[0];
                if (!isHex3(address)) {
                    System.out.println("HATA: Geçersiz adres → " + address);
                    continue;
                }

                if (parts.length == 2 && parts[1].length() == 4 && isHexString(parts[1])) {
                    String hex = parts[1].toUpperCase();
                    String binary = hexToBinary(hex);
                    System.out.printf("%-3s  %-19s %s%n%n"
, address, formatBinary(binary), "(" + hex + ")");
                    continue;
                }

                String mnemonic = parts[1].toUpperCase();
                OpDefinition inst = OpDefinition.fromMnemonic(mnemonic);

                if (inst == null) {
                    System.out.println(address + " HATA: Tanınmayan komut → " + mnemonic);
                    continue;
                }

                boolean isIndirect = isIndirectMode(parts);
                if (isIndirect == false && hasInvalidI(parts)) {
                    System.out.println(address + " HATA: 'I' yalnızca operand sonrası ve tek olabilir.");
                    continue;
                }

                if (!inst.isMemoryInstruction()) {
                    String hex = String.format("%04X", inst.getCode());
                    String binary = hexToBinary(hex);
                    System.out.printf("%-3s  %-19s %s%n%n"
, address, formatBinary(binary), "(" + hex + ")");
                    continue;
                }

                if (parts.length < 3) {
                    System.out.println(address + " HATA: Operand eksik → " + mnemonic);
                    continue;
                }

                String operand = parts[2];
                if (!isHex3(operand)) {
                    System.out.println(address + " HATA: Geçersiz operand → " + operand);
                    continue;
                }

                int opcodeVal = inst.getCode();
                int operandVal = Integer.parseInt(operand, 16);
                String indirBit = isIndirect ? "1" : "0";

                String binaryOpcode =
                        String.format("%3s", Integer.toBinaryString(opcodeVal)).replace(" ", "0");

                String binaryAddr =
                        String.format("%12s", Integer.toBinaryString(operandVal)).replace(" ", "0");

                String fullBinary = indirBit + binaryOpcode + binaryAddr;

                String hex = String.format("%04X", Integer.parseInt(fullBinary, 2));

                System.out.printf("%-3s  %-19s %s%n%n"
, address, formatBinary(fullBinary), "(" + hex + ")");
            }

        } catch (IOException e) {
            System.out.println("HATA: Dosya okunamadı → " + e.getMessage());
        }
    }


    private boolean hasInvalidI(String[] parts) {
        int count = 0;
        for (String p : parts) {
            if (p.equalsIgnoreCase("I")) count++;
        }
        return count > 1;
    }


    private boolean isIndirectMode(String[] parts) {
        boolean found = false;

        for (int i = 2; i < parts.length; i++) {
            if (parts[i].equalsIgnoreCase("I")) {
                if (found) return false;
                found = true;
            }
        }

        return found;
    }


    private boolean isHex3(String txt) {
        if (txt == null || txt.length() != 3) return false;

        for (char c : txt.toCharArray()) {
            boolean digit = (c >= '0' && c <= '9');
            boolean upper = (c >= 'A' && c <= 'F');
            boolean lower = (c >= 'a' && c <= 'f');

            if (!(digit || upper || lower)) {
                return false;
            }
        }
        return true;
    }


    private boolean isHexString(String txt) {
        if (txt == null) return false;

        for (char c : txt.toCharArray()) {
            boolean digit = (c >= '0' && c <= '9');
            boolean upper = (c >= 'A' && c <= 'F');
            boolean lower = (c >= 'a' && c <= 'f');

            if (!(digit || upper || lower)) return false;
        }
        return true;
    }


    private String hexToBinary(String hex) {
        return String.format("%16s",
                Integer.toBinaryString(Integer.parseInt(hex, 16))).replace(" ", "0");
    }


    private String formatBinary(String binary) {
        return binary.substring(0, 4) + " | " +
               binary.substring(4, 8) + " | " +
               binary.substring(8, 12) + " | " +
               binary.substring(12);
    }

}
