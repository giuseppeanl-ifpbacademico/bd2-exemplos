package com.ads.bd2.cassandra;

import java.math.BigDecimal;
import java.util.Date;

import com.ads.bd2.cassandra.dao.CassandraUtils;
import com.ads.bd2.cassandra.dao.DAOCassandraCliente;
import com.ads.bd2.cassandra.dao.DAOCassandraPedido;
import com.ads.bd2.cassandra.modelo.Cliente;
import com.ads.bd2.cassandra.modelo.Pedido;
import com.datastax.oss.driver.api.core.CqlSession;

public class Main {

    public static void main(String[] args) {
        CqlSession cassandraSession = CassandraUtils.getSession();
        try {
            DAOCassandraCliente clienteDao = new DAOCassandraCliente();
            DAOCassandraPedido pedidoDao = new DAOCassandraPedido();

            Cliente cliente = new Cliente();
            cliente.setNome("João Silva");
            cliente.setEmail("joao@example.com");
            cliente.setTelefone("11999990000");
            cliente.setDataCadastro(new Date());

            if (clienteDao.insertOne(cliente) == null) {
                System.out.println("Não foi possível criar o cliente.");
                return;
            }
            System.out.println("Cliente criado:");
            imprimirCliente(cliente);

            cliente.setTelefone("11988887777");
            if (clienteDao.updateOne(cliente.getIdCliente(), cliente) == null) {
                System.out.println("Não foi possível atualizar o telefone do cliente.");
                return;
            }
            System.out.println("\nTelefone do cliente atualizado:");
            imprimirCliente(cliente);

            Pedido primeiroPedido = new Pedido();
            primeiroPedido.setIdCliente(cliente.getIdCliente());
            primeiroPedido.setDataPedido(new Date());
            primeiroPedido.setValorTotal(new BigDecimal("129.90"));
            primeiroPedido.setStatus("PENDENTE");
            if (pedidoDao.insertOne(primeiroPedido) == null) {
                System.out.println("Não foi possível criar o primeiro pedido.");
                return;
            }
            System.out.println("\nPrimeiro pedido criado:");
            imprimirPedido(primeiroPedido);

            Pedido segundoPedido = new Pedido();
            segundoPedido.setIdCliente(cliente.getIdCliente());
            segundoPedido.setDataPedido(new Date());
            segundoPedido.setValorTotal(new BigDecimal("49.90"));
            segundoPedido.setStatus("PROCESSANDO");
            if (pedidoDao.insertOne(segundoPedido) == null) {
                System.out.println("Não foi possível criar o segundo pedido.");
                return;
            }
            System.out.println("\nSegundo pedido criado:");
            imprimirPedido(segundoPedido);

            segundoPedido.setValorTotal(new BigDecimal("59.90"));
            if (pedidoDao.updateOne(
                    cliente.getIdCliente(), segundoPedido.getId(), segundoPedido) == null) {
                System.out.println("Não foi possível atualizar o valor do segundo pedido.");
                return;
            }
            System.out.println("\nValor do segundo pedido atualizado:");
            imprimirPedido(segundoPedido);

            System.out.println("\nTodos os pedidos do cliente:");
            pedidoDao.findAll(cliente.getIdCliente())
                    .forEach(Main::imprimirPedido);

            Long pedidosRemovidos = pedidoDao.deleteMany(cliente.getIdCliente());
            System.out.println("\nPedidos removidos do cliente: " + pedidosRemovidos);

            Cliente clienteRemovido = clienteDao.deleteOne(cliente.getIdCliente());
            System.out.println(clienteRemovido == null
                    ? "Não foi possível remover o cliente."
                    : "Cliente removido após a remoção dos pedidos.");
        } finally {
            cassandraSession.close();
        }
    }

    private static void imprimirCliente(Cliente cliente) {
        System.out.printf(
                "ID: %s | Nome: %s | E-mail: %s | Telefone: %s | Cadastro: %s%n",
                cliente.getIdCliente(),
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
