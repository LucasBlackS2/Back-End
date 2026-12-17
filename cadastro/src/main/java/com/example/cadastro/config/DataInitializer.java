package com.example.cadastro.config;

import com.example.cadastro.entity.Cadastro;
import com.example.cadastro.entity.Funcionario;
import com.example.cadastro.entity.Login;
import com.example.cadastro.entity.Cronograma;
import com.example.cadastro.entity.NomeEtapa;
import com.example.cadastro.repository.CadastroRepository;
import com.example.cadastro.repository.CronogramaRepository;
import com.example.cadastro.repository.FuncionarioRepository;
import com.example.cadastro.repository.LoginRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    private final FuncionarioRepository funcionarioRepository;
    private final CadastroRepository cadastroRepository;
    private final LoginRepository loginRepository;
    private final CronogramaRepository cronogramaRepository;

    public DataInitializer(FuncionarioRepository funcionarioRepository, CadastroRepository cadastroRepository, LoginRepository loginRepository, CronogramaRepository cronogramaRepository) {
        this.funcionarioRepository = funcionarioRepository;
        this.cadastroRepository = cadastroRepository;
        this.loginRepository = loginRepository;
        this.cronogramaRepository = cronogramaRepository;
    }

    @Override
    public void run(String... args) {
        criarUsuario("lucas", "lucas@hotmail.com", "1234");
        criarUsuario("luiz", "luiz@hotmail.com", "1234");
        criarUsuario("Luan", "Luan@hotmail.com", "luan");
        criarUsuario("Jur", "Jurandi@hotmail.com", "Jur");
        criarEtapasDoCronograma();
    }

    private void criarUsuario(String nome, String email, String senha) {
        cadastroRepository.findByEmail(email)
                .orElseGet(() -> cadastroRepository.save(new Cadastro(null, nome, email, senha)));

        loginRepository.findByEmail(email)
                .orElseGet(() -> loginRepository.save(new Login(null, nome, email, senha)));


    }

    // O app marca as etapas pelo ID (1 a 9), então elas precisam existir no banco.
    private void criarEtapasDoCronograma() {
        NomeEtapa[] etapas = NomeEtapa.values();
        for (int i = 0; i < etapas.length; i++) {
            long id = i + 1L;
            if (!cronogramaRepository.existsById(id)) {
                Cronograma etapa = new Cronograma();
                etapa.setId(id);
                etapa.setEtapa(i + 1);
                etapa.setNomeEtapa(etapas[i]);
                etapa.setConcluida(false);
                cronogramaRepository.save(etapa);
            }
        }
    }
}
