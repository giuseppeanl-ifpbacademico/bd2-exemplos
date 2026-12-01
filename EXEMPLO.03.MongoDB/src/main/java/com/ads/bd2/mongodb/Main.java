package com.ads.bd2.mongodb;

import java.math.BigDecimal;
import java.util.Date;

import org.bson.types.ObjectId;

import com.ads.bd2.mongodb.dao.DAOMongoDBCliente;
import com.ads.bd2.mongodb.dao.DAOMongoDBPedido;
import com.ads.bd2.mongodb.dao.MongoUtils;
import com.ads.bd2.mongodb.modelo.Cliente;
import com.ads.bd2.mongodb.modelo.Pedido;
import com.mongodb.client.MongoClient;

public class Main {

    public static void main(String[] args) {
        MongoClient mongoClient = MongoUtils.getClient();
        try {
            DAOMongoDBCliente dao = new DAOMongoDBCliente();

            Cliente cliente = new Cliente();
            cliente.setNome("João Silva");
            cliente.setEmail("joao@example.com");
            cliente.setTelefone("11999990000");
            cliente.setDataCadastro(new Date());

            Cliente inserido = dao.insertOne(cliente);
            if (inserido == null) {
                System.out.println("Não foi possível inserir o cliente.");
                return;
            }

            DAOMongoDBPedido pedidoDao = new DAOMongoDBPedido();

            Pedido primeiroPedido = new Pedido();
            primeiroPedido.setIdCliente(cliente.getId());
            primeiroPedido.setDataPedido(new Date());
            primeiroPedido.setValorTotal(new BigDecimal("129.90"));
            primeiroPedido.setStatus("PENDENTE");
            Pedido primeiroPedidoInserido = pedidoDao.insertOne(primeiroPedido);
            System.out.println(primeiroPedidoInserido == null
                    ? "Não foi possível inserir o primeiro pedido."
                    : "Primeiro pedido inserido para o cliente " + cliente.getId() + ".");

            Pedido segundoPedido = new Pedido();
            segundoPedido.setIdCliente(cliente.getId());
            segundoPedido.setDataPedido(new Date());
            segundoPedido.setValorTotal(new BigDecimal("49.90"));
            segundoPedido.setStatus("PROCESSANDO");
            Pedido segundoPedidoInserido = pedidoDao.insertOne(segundoPedido);
            System.out.println(segundoPedidoInserido == null
                    ? "Não foi possível inserir o segundo pedido."
                    : "Segundo pedido inserido para o cliente " + cliente.getId() + ".");

            System.out.println("\nBusca por ID:");
            imprimirCliente(dao.findOne(cliente.getId()));

            System.out.println("\nTodos os clientes:");
            dao.findAll().forEach(Main::imprimirCliente);

            Cliente dadosAtualizados = new Cliente();
            dadosAtualizados.setNome("João Silva");
            dadosAtualizados.setEmail("joao.silva@example.com");
            dadosAtualizados.setTelefone("11988887777");
            dadosAtualizados.setDataCadastro(cliente.getDataCadastro());

            Cliente atualizado = dao.updateOne(cliente.getId(), dadosAtualizados);
            System.out.println(atualizado == null
                    ? "\nCliente não encontrado para atualização."
                    : "\nCliente atualizado.");

            Cliente clienteInexistente = new Cliente();
            clienteInexistente.setId(new ObjectId());
            clienteInexistente.setNome("Maria Silva");
            clienteInexistente.setEmail("maria.silva@example.com");
            clienteInexistente.setTelefone("123456789");
            clienteInexistente.setDataCadastro(cliente.getDataCadastro());

            Cliente atualizacaoInexistente = dao.updateOne(
                    clienteInexistente.getId(), clienteInexistente);
            System.out.println(atualizacaoInexistente == null
                    ? "\nUpdate não realizado: nenhum cliente possui o ID "
                            + clienteInexistente.getId() + " (retorno null)."
                    : "\nCliente atualizado.");

            System.out.println("\nCliente após atualização:");
            imprimirCliente(dao.findOne(cliente.getId()));

            Cliente removido = dao.deleteOne(cliente.getId());
            System.out.println(removido == null
                    ? "\nCliente não encontrado para remoção."
                    : "\nCliente removido.");

            System.out.println("\nClientes restantes:");
            dao.findAll().forEach(Main::imprimirCliente);

            System.out.println("\nPedidos com status PROCESSANDO:");
            pedidoDao.find(null, "PROCESSANDO").forEach(Main::imprimirPedido);

            Long pedidosRemovidos = pedidoDao.deleteMany(cliente.getId());
            System.out.println(pedidosRemovidos == null
                    ? "\nNão foi possível remover os pedidos do cliente."
                    : "\nPedidos removidos do cliente: " + pedidosRemovidos);
        } finally {
            mongoClient.close();
        }
    }

    private static void imprimirCliente(Cliente cliente) {
        if (cliente == null) {
            System.out.println("Cliente não encontrado.");
            return;
        }

        System.out.printf(
                "ID: %s | Nome: %s | E-mail: %s | Telefone: %s | Cadastro: %s%n",
                cliente.getId(),
                cliente.getNome(),
                cliente.getEmail(),
                cliente.getTelefone(),
                cliente.getDataCadastro());
    }

    private static void imprimirPedido(Pedido pedido) {
        System.out.printf(
                "ID: %s | Cliente: %s | Data: %s | Total: %s | Status: %s%n",
                pedido.getId(),
                pedido.getIdCliente(),
                pedido.getDataPedido(),
                pedido.getValorTotal(),
                pedido.getStatus());
    }
}