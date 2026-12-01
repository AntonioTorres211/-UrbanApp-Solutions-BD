
package br.com.cidade_atende_mini.controller;

import br.com.cidade_atende_mini.model.Solicitacao;
import br.com.cidade_atende_mini.model.UsuarioRole;
import br.com.cidade_atende_mini.service.SolicitacaoService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/adm")
public class AdminController {

    private final SolicitacaoService solicitacaoService;

    public AdminController(SolicitacaoService solicitacaoService) {
        this.solicitacaoService = solicitacaoService;
    }

    @GetMapping
    public String painel(
            Model model,
            HttpServletRequest request,
            @RequestParam(required = false) Integer prioridade,
            @RequestParam(required = false) String tipo,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim) {

        HttpSession session = sessaoAdmin(request);

        if (session == null) {
            return "redirect:/";
        }

        LocalDateTime inicio = dataInicio != null
                ? dataInicio.atStartOfDay()
                : null;

        LocalDateTime fim = dataFim != null
                ? dataFim.atTime(LocalTime.MAX)
                : null;

        List<Solicitacao> solicitacoes =
                solicitacaoService.filtrarSolicitacoes(
                        prioridade,
                        tipo,
                        inicio,
                        fim
                );

        List<Solicitacao> abertas = solicitacoes.stream()
                .filter(s -> "ABERTA".equalsIgnoreCase(s.getStatus()))
                .collect(Collectors.toList());

        List<Solicitacao> fechadas = solicitacoes.stream()
                .filter(s -> "FECHADA".equalsIgnoreCase(s.getStatus())
                        || "CONCLUIDA".equalsIgnoreCase(s.getStatus()))
                .collect(Collectors.toList());

        model.addAttribute("nomeUsuario",
                session.getAttribute("authenticatedName"));

        model.addAttribute("solicitacoesAbertas", abertas);
        model.addAttribute("solicitacoesFechadas", fechadas);

        model.addAttribute("prioridadeSelecionada", prioridade);
        model.addAttribute("tipoSelecionado", tipo);
        model.addAttribute("dataInicio", dataInicio);
        model.addAttribute("dataFim", dataFim);

        return "adm";
    }

    @PostMapping("/solicitacoes/{id}/fechar")
    public String fecharSolicitacao(
            @PathVariable Integer id,
            HttpServletRequest request) {

        if (sessaoAdmin(request) == null) {
            return "redirect:/";
        }

        solicitacaoService.fecharSolicitacao(id);
        return "redirect:/adm";
    }

    @PostMapping("/solicitacoes/{id}/excluir")
    public String excluirSolicitacao(
            @PathVariable Integer id,
            HttpServletRequest request) {

        if (sessaoAdmin(request) == null) {
            return "redirect:/";
        }

        solicitacaoService.excluirSolicitacao(id);
        return "redirect:/adm";
    }

    private HttpSession sessaoAdmin(HttpServletRequest request) {
        HttpSession session = request.getSession(false);

        if (session == null
                || !UsuarioRole.ADMIN.name().equals(
                        session.getAttribute("authenticatedRole"))) {
            return null;
        }

        return session;
    }
}
