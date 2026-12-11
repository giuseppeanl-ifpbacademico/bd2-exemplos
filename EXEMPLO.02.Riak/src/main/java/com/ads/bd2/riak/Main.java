package com.ads.bd2.riak;

import com.ads.bd2.riak.dao.FraseDAO;
import com.ads.bd2.riak.dao.RiakUtils;
import com.ads.bd2.riak.dao.LivroDAO;
import com.ads.bd2.riak.modelo.Livro;
import com.ads.bd2.riak.modelo.Autor;
import java.util.Date;

public class Main {

    public static void main(String[] args) {
        try {
            FraseDAO fraseDAO = new FraseDAO();

            //BUSCANDO PELA KEY
            String key = "proverbio2";
            String frase = fraseDAO.fetch(key);

            System.out.println("Frase recuperada com a key '" + key + "': " + frase);
            
            //BUSCANDO TODOS
            System.out.println(fraseDAO.fetchAll());


            //PERSISTINDO UMA FRASE 01
            fraseDAO.store("proverbio1", "A pressa é inimiga da perfeição");
            System.out.println("Frase gravada com a key 'proverbio1'");

            //PERSISTINDO UMA FRASE 02
            fraseDAO.store("proverbio2", "Casa de ferreiro espeto de pau");
            System.out.println("Frase gravada com a key 'proverbio2'");
            
            //BUSCANDO TODOS
            System.out.println(fraseDAO.fetchAll());

            //ATUALIZANDO FRASE 01
            fraseDAO.update("proverbio1", "Agua mole em pedra dura tanto bate até que fura");
            System.out.println("Frase atualizada com a key 'proverbio1'");
            System.out.println(fraseDAO.fetchAll());

             //REEMOVENDO FRASE 02
            fraseDAO.delete("proverbio2");
            System.out.println("Frase removida com a key 'proverbio2'");

             //BUSCANDO TODOS
            System.out.println(fraseDAO.fetchAll());

            //REMOVENDO TODAS AS FRASES
            fraseDAO.deleteAll();
            System.out.println("Frases removidas");
            System.out.println(fraseDAO.fetchAll());

            LivroDAO livroDAO = new LivroDAO();      

            Livro livro = new Livro();
            livro.setTitulo("Menino de Engenho");
            livro.setResumo("...");
            livro.setIsbn("31321323132-0000");
            livro.setCopiasObtidas(5);

            Autor autor = new Autor();
            autor.setNome("Jose Lins do Rego");
            autor.setDataNascimento(new Date());
            livro.setAutor(autor);

            livroDAO.store(livro.getIsbn(), livro);
            System.out.println("Menino de engenho gravado no Riak com sucesso");
           
            Livro livroRecuperado = livroDAO.fetch(livro.getIsbn());
            System.out.println("Objeto livro recuperado(consultado) do Riak com sucesso");
            assert(livro.getClass() == livroRecuperado.getClass());
            assert(livro.getTitulo().equals(livroRecuperado.getTitulo()));
            assert(livro.getAutor().equals(livroRecuperado.getAutor()));
                      

            // Atualizando o livro com mais copias
            livroRecuperado.setCopiasObtidas(200);
            livroDAO.update(livro.getIsbn(), livroRecuperado);
            System.out.println("Successo! Todos os testes de atualizacao passaram!");

            //removendo livro
            livroDAO.delete(livro.getIsbn());
            System.out.println("Successo! Livro removido com sucesso!");

        } finally {
            RiakUtils.getClient().shutdown();   
        }
    }

}
