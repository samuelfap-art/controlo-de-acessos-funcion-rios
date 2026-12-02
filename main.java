// Sistema de controlo de acessos

import java.io.*; // Importa ferramentas para entrada/saída de dados e tratamento de erros de ficheiros
import java.nio.file.*; // Importa ferramentas modernas para ler e escrever ficheiros CSV de uma só vez
import java.security.MessageDigest; // Importa a ferramenta de segurança para gerar hashes criptográficos (SHA-256)
import java.time.LocalDateTime; // Importa a classe que obtém a data e a hora atuais do sistema
import java.time.format.DateTimeFormatter; // Importa o formatador que funciona como "molde" para organizar a data e a hora
import java.util.*; // Importa utilitários como o Scanner (ler teclado) e List (listas de dados)

public class Main // Define a classe principal do programa
{ // Abre o bloco da classe Main
	public static void main(String[] args) { // Método principal onde a execução do programa começa
		Scanner leitor = new Scanner (System.in); // Cria um leitor para captar o que o utilizador escreve na consola
		System.out.print ("Aproxime o dedo do scanner: "); // Mostra a mensagem na consola a pedir a leitura biométrica
		String leituraCodigo = leitor.nextLine().trim(); // Lê o texto digitado, remove espaços extras nas pontas e guarda na variável
		
		try { // Inicia um bloco protegido para executar código que pode gerar erros (encriptação e ficheiros)
		    MessageDigest encriptador = MessageDigest.getInstance("SHA-256"); // Prepara o motor de encriptação usando o algoritmo SHA-256
            byte[] bytesEncriptados = encriptador.digest(leituraCodigo.getBytes("UTF-8")); // Converte o texto em bytes (UTF-8) e aplica o algoritmo SHA-256
		    StringBuilder constructorTexto = new StringBuilder(); // Cria um "bloco de notas" vazio onde vamos juntar os caracteres um a um
		    for (byte b : bytesEncriptados){ // Percorre cada byte 'b' que está dentro da lista bytesEncriptados
		        constructorTexto.append(String.format("%02x", b)); // Converte cada byte em 2 caracteres hexadecimais (0-9 e a-f) e cola-os no constructorTexto
		    } // Fecha o ciclo de conversão dos bytes
		    String hashGerado = constructorTexto.toString(); // Fecha o bloco de notas e guarda o hash final completo em texto

		    List<String> linhas = Files.readAllLines(Paths.get("funcionarios.csv")); // Lê todas as linhas do ficheiro funcionarios.csv para uma lista
		    boolean acessoAutorizado = false; // Cria a variável de controlo de acesso, começando como falso por segurança
		    String nomeFuncionario = "Desconhecido"; // Define um nome padrão caso a impressão digital não seja encontrada
		    for (String linha : linhas){ // Percorre o ficheiro funcionarios.csv uma linha de cada vez
		        String[] dados = linha.split(";"); // Divide a linha atual em colunas sempre que encontra um ponto e vírgula (;)
		        if (dados.length >= 4 && dados[3].trim().equals(hashGerado)) { // Verifica se a linha tem 4 colunas e se a 4ª coluna (hash) é igual ao hash gerado
		            acessoAutorizado = true; // Marca o acesso como autorizado (verdadeiro)
                    nomeFuncionario = dados[1].trim(); // Guarda o nome do funcionário que está na 2ª coluna
                    break; // Interrompe a procura porque o funcionário já foi encontrado
                } // Fecha o bloco de verificação (if)

		    } // Fecha o ciclo de leitura das linhas do ficheiro
		    if (acessoAutorizado) { // Verifica se o acesso foi autorizado
                System.out.println("Acesso permitido! Bem-vindo(a), " + nomeFuncionario); // Mostra mensagem de boas-vindas com o nome do funcionário
            } // Fecha o bloco if
            else { // Caso o acesso não tenha sido autorizado
                 System.out.println("Acesso negado! Impressão digital não reconhecida."); // Mostra mensagem de erro na consola
            } // Fecha o bloco else
            
            LocalDateTime agora = LocalDateTime.now(); // Captura a data e a hora exatas do computador neste momento
            DateTimeFormatter formatoData = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"); // Define o formato da data e hora (dia/mês/ano horas:minutos:segundos)
            String dataHora = agora.format(formatoData); // Aplica o formato definido à data/hora atual e guarda como texto
            String estado = acessoAutorizado ? "PERMITIDO" : "NEGADO"; // Define o texto "PERMITIDO" se acessoAutorizado for true, ou "NEGADO" se for false
            String linhaRegisto = dataHora + "," + nomeFuncionario + "," + estado + "\n"; // Constrói a linha final de registo com data, nome, estado e quebra de linha
            Files.write(Paths.get("registos.csv"), linhaRegisto.getBytes("UTF-8"), StandardOpenOption.CREATE, StandardOpenOption.APPEND); // Cria o ficheiro registos.csv (se não existir) e adiciona a nova linha no fim
		} // Fecha o bloco protegido (try)
		
        catch (Exception e) { // Captura qualquer erro que ocorra dentro do bloco try para evitar que o programa falhe abruptamente
            System.out.println("Erro ao processar o acesso: " + e.getMessage()); // Mostra uma mensagem amigável com a descrição do erro ocorrido
        } // Fecha o bloco de tratamento de erros (catch)
		
	} // Fecha o método main
} // Fecha a classe Main
