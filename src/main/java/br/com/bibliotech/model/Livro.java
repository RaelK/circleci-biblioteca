package br.com.bibliotech.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Livro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = false)
    private String autor;

    @Column(nullable = false, unique = true)
    private String isbn;

    private int totalExemplares;

    private int exemplaresDisponiveis;

    protected Livro() {
    }

    public Livro(String titulo, String autor, String isbn, int totalExemplares) {
        this.titulo = titulo;
        this.autor = autor;
        this.isbn = isbn;
        this.totalExemplares = totalExemplares;
        this.exemplaresDisponiveis = totalExemplares;
    }

    public boolean isDisponivel() {
        return exemplaresDisponiveis > 0;
    }

    public void emprestarExemplar() {
        if (!isDisponivel()) {
            throw new IllegalStateException("Não há exemplares disponíveis do livro " + titulo);
        }
        exemplaresDisponiveis--;
    }

    public void devolverExemplar() {
        if (exemplaresDisponiveis >= totalExemplares) {
            throw new IllegalStateException("Todos os exemplares do livro " + titulo + " já estão disponíveis");
        }
        exemplaresDisponiveis++;
    }

    public void atualizarDados(String titulo, String autor, int totalExemplares) {
        int emprestados = this.totalExemplares - this.exemplaresDisponiveis;
        if (totalExemplares < emprestados) {
            throw new IllegalStateException("O total de exemplares não pode ser menor que os " + emprestados + " emprestados");
        }
        this.titulo = titulo;
        this.autor = autor;
        this.totalExemplares = totalExemplares;
        this.exemplaresDisponiveis = totalExemplares - emprestados;
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getAutor() {
        return autor;
    }

    public String getIsbn() {
        return isbn;
    }

    public int getTotalExemplares() {
        return totalExemplares;
    }

    public int getExemplaresDisponiveis() {
        return exemplaresDisponiveis;
    }
}
