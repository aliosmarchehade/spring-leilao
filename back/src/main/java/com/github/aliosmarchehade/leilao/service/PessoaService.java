package com.github.aliosmarchehade.leilao.service;


import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.thymeleaf.context.Context;

import com.github.aliosmarchehade.leilao.exception.NaoEncontradoExcecao;
import com.github.aliosmarchehade.leilao.model.Perfil;
import com.github.aliosmarchehade.leilao.model.Pessoa;
import com.github.aliosmarchehade.leilao.model.PessoaPerfil;
import com.github.aliosmarchehade.leilao.repository.PerfilRepository;
import com.github.aliosmarchehade.leilao.repository.PessoaRepository;

import jakarta.transaction.Transactional;

@Service
public class PessoaService implements UserDetailsService{
    @Autowired
    private PessoaRepository pessoaRepository;


    @Autowired
    private MessageSource messageSource;

    @Autowired
    private EmailService emailService;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Autowired
private PerfilRepository perfilRepository;

public Pessoa inserir(Pessoa pessoa){

    pessoa.setSenha(encoder.encode(pessoa.getSenha()));

    // Perfil USER padrão
    Perfil perfilUser = perfilRepository.findByNome("USER")
            .orElseThrow(() -> new RuntimeException("Perfil USER não encontrado"));

    PessoaPerfil pessoaPerfil = new PessoaPerfil();
    pessoaPerfil.setPerfil(perfilUser);
    pessoaPerfil.setPessoa(pessoa);

    pessoa.setPessoaPerfil(List.of(pessoaPerfil));

    Pessoa pessoaCadastrada = pessoaRepository.save(pessoa);

    enviarEmailSucesso(pessoaCadastrada);
    return pessoaCadastrada;
}


    private void enviarEmailSucesso(Pessoa pessoa){
        Context context = new Context();
        context.setVariable("nome", pessoa.getNome());
        emailService.emailTemplate
        (pessoa.getEmail(),"Cadastro Sucesso", context, "cadastroSucesso");

    }

    public Pessoa alterar(Pessoa pessoa) {

        Pessoa pessoaBanco = buscarPorId(pessoa.getId());
    
        Pessoa usuarioAutenticado = getUsuarioAutenticado();
    
        if (!isAdmin() &&
                !pessoaBanco.getId().equals(usuarioAutenticado.getId())) {
            throw new RuntimeException(
                    "Você não tem permissão para alterar esta pessoa");
        }
    
        pessoaBanco.setNome(pessoa.getNome());
        pessoaBanco.setEmail(pessoa.getEmail());
    
        return pessoaRepository.save(pessoaBanco);
    }

    public void deletar(Long id) {

        if (!isAdmin()) {
            throw new RuntimeException(
                    "Somente administradores podem excluir pessoas");
        }
    
        Pessoa pessoaBanco = buscarPorId(id);
    
        pessoaRepository.delete(pessoaBanco);
    }

    // public void deletar(Long id){
    //     Pessoa pessoaBanco = buscarPorId(id);
    //     pessoaRepository.delete(pessoaBanco);
    // }

    public Pessoa buscarPorId(Long id){
        return pessoaRepository.findById(id)
            .orElseThrow(()->new NaoEncontradoExcecao(messageSource.getMessage("pessoa.notfound",
                new Object[] {id},
                    LocaleContextHolder.getLocale())));
    }

    public Page<Pessoa> buscarTodos(Pageable pageable){
        return pessoaRepository.findAll(pageable);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return pessoaRepository.findByEmail(username).orElseThrow(() -> new UsernameNotFoundException("Pessoa nao encontrada"));
    }

    @Transactional
    public void solicitarRecuperacao(String email){
        Pessoa pessoa = pessoaRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("Usuário Não Encontrado"));

        String codigo = UUID.randomUUID().toString().substring(0,6).toUpperCase();
        pessoa.setCodigoValidacao(codigo);
        pessoa.setValidadeCodigoValidacao(LocalDateTime.now().plusMinutes(30));
        pessoaRepository.save(pessoa);

        Context context = new Context();
        context.setVariable("nome", pessoa.getNome());
        context.setVariable("codigo", codigo);

        emailService.emailTemplate(
            pessoa.getEmail(),
            "Recuperação de Senha",
            context,
            "recuperarSenha" 
            );
    }

    @Transactional
    public void alterarSenhaComCodigo(String email, String codigo, String novaSenha){
        Pessoa pessoa = pessoaRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        if(pessoa.getCodigoValidacao() == null || !pessoa.getCodigoValidacao().equals(codigo)||
        pessoa.getValidadeCodigoValidacao().isBefore(LocalDateTime.now())){
            throw new RuntimeException("Código expirado ou inválido!");
        }

        pessoa.setSenha(encoder.encode(novaSenha));

        pessoa.setCodigoValidacao(null);
        pessoa.setValidadeCodigoValidacao(null);
        pessoaRepository.save(pessoa);
    }
    private boolean isAdmin() {
    Authentication autenticacao =
            SecurityContextHolder.getContext().getAuthentication();

    return autenticacao != null &&
            autenticacao.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ADMIN"));
}

private Pessoa getUsuarioAutenticado() {
    Authentication autenticacao =
            SecurityContextHolder.getContext().getAuthentication();

    if (autenticacao == null || !autenticacao.isAuthenticated()) {
        throw new RuntimeException("Usuário não autenticado");
    }

    return pessoaRepository.findByEmail(autenticacao.getName())
            .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
}
}

