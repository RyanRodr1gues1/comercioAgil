package comercioagil.util;

public class ValidadorDados {

    public static String limparNumeros(String texto) {
        if (texto == null) {
            return "";
        }
        String apenasNumeros = "";
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (Character.isDigit(c)) {
                apenasNumeros = apenasNumeros + c;
            }
        }
        return apenasNumeros;
    }

    public static boolean isCpfValido(String cpf) {
        String numeros = limparNumeros(cpf);

        if (numeros.length() != 11) {
            return false;
        }

        // Rejeita CPFs com todos os dígitos iguais (ex: 111.111.111-11)
        boolean todosIguais = true;
        char primeiro = numeros.charAt(0);
        for (int i = 1; i < 11; i++) {
            if (numeros.charAt(i) != primeiro) {
                todosIguais = false;
                break;
            }
        }
        if (todosIguais) {
            return false;
        }

        // Cálculo do 1º dígito verificador
        int soma = 0;
        int peso = 10;
        for (int i = 0; i < 9; i++) {
            int digito = Character.getNumericValue(numeros.charAt(i));
            soma = soma + (digito * peso);
            peso--;
        }
        int resto = 11 - (soma % 11);
        int digito1 = (resto >= 10) ? 0 : resto;

        if (digito1 != Character.getNumericValue(numeros.charAt(9))) {
            return false;
        }

        // Cálculo do 2º dígito verificador
        soma = 0;
        peso = 11;
        for (int i = 0; i < 10; i++) {
            int digito = Character.getNumericValue(numeros.charAt(i));
            soma = soma + (digito * peso);
            peso--;
        }
        resto = 11 - (soma % 11);
        int digito2 = (resto >= 10) ? 0 : resto;

        return digito2 == Character.getNumericValue(numeros.charAt(10));
    }

    public static String formatarCpf(String cpf) {
        String numeros = limparNumeros(cpf);
        if (numeros.length() != 11) {
            return cpf;
        }
        return numeros.substring(0, 3) + "." +
               numeros.substring(3, 6) + "." +
               numeros.substring(6, 9) + "-" +
               numeros.substring(9, 11);
    }

    public static boolean isEmailValido(String email) {
        if (email == null) {
            return false;
        }
        String limpo = email.trim();
        if (limpo.isEmpty() || limpo.contains(" ")) {
            return false;
        }
        int posArroba = limpo.indexOf('@');
        int posPonto = limpo.lastIndexOf('.');
        return posArroba > 0 && posPonto > (posArroba + 1) && posPonto < (limpo.length() - 1);
    }

    public static boolean isCepValido(String cep) {
        String numeros = limparNumeros(cep);
        return numeros.length() == 8;
    }

    public static String formatarCep(String cep) {
        String numeros = limparNumeros(cep);
        if (numeros.length() != 8) {
            return cep;
        }
        return numeros.substring(0, 5) + "-" + numeros.substring(5, 8);
    }
}
