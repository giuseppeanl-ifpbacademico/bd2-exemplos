package com.ads.bd2.cassandra.dao;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.bson.types.ObjectId;

import com.ads.bd2.cassandra.modelo.Pedido;
import com.datastax.oss.driver.api.core.CqlSession;
import com.datastax.oss.driver.api.core.cql.PreparedStatement;
import com.datastax.oss.driver.api.core.cql.Row;

/**
 * Acesso a pedidos no Cassandra, particionados por cliente e ordenados pelo
 * ID do pedido.
 */
public class DAOCassandraPedido {
    private static final String TABLE = CassandraUtils.KEYSPACE_NAME + ".pedidos";

    private final CqlSession session;
    private final PreparedStatement findOneStatement;
    private final PreparedStatement findByClienteStatement;
    private final PreparedStatement insertStatement;
    private final PreparedStatement updateStatement;
    private final PreparedStatement deleteStatement;
    private final PreparedStatement deleteByClienteStatement;


    /**
     * Garante a tabela e prepara as instruções CQL.
     */
    public DAOCassandraPedido() {
        session = CassandraUtils.getSession();
        session.execute("CREATE TABLE IF NOT EXISTS " + TABLE
                + " (id_cliente uuid, id_pedido text, status text,"
                + " data_pedido timestamp, valor_total decimal,"
                + " PRIMARY KEY ((id_cliente), id_pedido))");

        findOneStatement = session.prepare(
                "SELECT * FROM " + TABLE + " WHERE id_cliente = ? AND id_pedido = ?");
        findByClienteStatement = session.prepare(
                "SELECT * FROM " + TABLE + " WHERE id_cliente = ?");

        insertStatement = session.prepare(
                "INSERT INTO " + TABLE
                        + " (id_cliente, status, id_pedido, data_pedido, valor_total)"
                        + " VALUES (?, ?, ?, ?, ?) IF NOT EXISTS");
        updateStatement = session.prepare(
                "UPDATE " + TABLE + " SET status = ?, data_pedido = ?, valor_total = ?"
                        + " WHERE id_cliente = ? AND id_pedido = ? IF EXISTS");
        deleteStatement = session.prepare(
                "DELETE FROM " + TABLE
                        + " WHERE id_cliente = ? AND id_pedido = ? IF EXISTS");
        deleteByClienteStatement = session.prepare(
                "DELETE FROM " + TABLE + " WHERE id_cliente = ?");
    }

    /**
     * Busca um pedido pela chave primária.
     *
     * @param idCliente chave de partição
     * @param idPedido ID do pedido
     * @return o pedido encontrado ou {@code null} se não existir
     */
    public Pedido findOne(UUID idCliente, ObjectId idPedido) {
        Objects.requireNonNull(idCliente);
        Objects.requireNonNull(idPedido);
        Row row = session.execute(findOneStatement.bind(
                idCliente, idPedido.toHexString())).one();
        return row == null ? null : toPedido(row);
    }

    /**
     * Busca todos os pedidos da partição do cliente informado.
     *
     * @param idCliente chave de partição do cliente
     * @return pedidos do cliente, ou lista vazia se não houver registros
     * @throws NullPointerException se o ID do cliente for {@code null}
     */
    public List<Pedido> findAll(UUID idCliente) {
        Objects.requireNonNull(idCliente);
        List<Pedido> result = new ArrayList<>();
        for (Row row : session.execute(findByClienteStatement.bind(idCliente))) {
            result.add(toPedido(row));
        }
        return result;
    }

    /**
     * Insere um pedido, gerando um {@link ObjectId} se necessário.
     *
     * @param pedido pedido a inserir; cliente é obrigatório por fazer parte da
     *               chave primária, e status é um dado obrigatório do pedido
     * @return o pedido inserido ou {@code null} se a chave primária já existir
     * @throws NullPointerException se o pedido, cliente ou status for {@code null}
     */
    public Pedido insertOne(Pedido pedido) {
        Objects.requireNonNull(pedido);
        Objects.requireNonNull(pedido.getIdCliente(), "pedido.idCliente");
        Objects.requireNonNull(pedido.getStatus(), "pedido.status");
        
        if (pedido.getId() == null) {
            pedido.setId(new ObjectId());
        }

        boolean inserted = session.execute(insertStatement.bind(
                pedido.getIdCliente(),
                pedido.getStatus(),
                pedido.getId().toHexString(),
                CassandraUtils.toInstant(pedido.getDataPedido()),
                pedido.getValorTotal())).wasApplied();
        return inserted ? pedido : null;
    }

    /**
     * Remove um pedido pela chave primária.
     *
     * @param idCliente chave de partição do cliente
     * @param idPedido ID do pedido
     * @return o pedido removido ou {@code null} se não existir
     */
    public Pedido deleteOne(UUID idCliente, ObjectId idPedido) {
        Pedido pedido = findOne(idCliente, idPedido);
        if (pedido == null) {
            return null;
        }

        boolean deleted = session.execute(deleteStatement.bind(
                idCliente, idPedido.toHexString())).wasApplied();
        return deleted ? pedido : null;
    }

    /**
     * Remove todos os pedidos de uma partição de cliente.
     *
     * @param idCliente chave de partição do cliente
     * @return número de pedidos removidos
     * @throws NullPointerException se o ID do cliente for {@code null}
     */
    public Long deleteMany(UUID idCliente) {
        List<Pedido> pedidosDoCliente = findAll(idCliente);
        session.execute(deleteByClienteStatement.bind(idCliente));
        return (long) pedidosDoCliente.size();
    }

    /**
     * Atualiza os dados do pedido identificado pelo cliente e pelo ID. O
     * cliente não pode mudar, pois é a chave de partição.
     *
     * @param idCliente chave de partição atual
     * @param idPedido ID do pedido
     * @param pedido novos dados
     * @return o pedido atualizado ou {@code null} se não existir ou a nova
     *         atualização não for aplicada
     * @throws IllegalArgumentException se o pedido indicar outro cliente
     */
    public Pedido updateOne(UUID idCliente, ObjectId idPedido, Pedido pedido) {
        Objects.requireNonNull(idCliente);
        Objects.requireNonNull(idPedido);
        Objects.requireNonNull(pedido);
        Objects.requireNonNull(pedido.getIdCliente(), "pedido.idCliente");
        Objects.requireNonNull(pedido.getStatus(), "pedido.status");
        if (!idCliente.equals(pedido.getIdCliente()) || !idPedido.equals(pedido.getId())) {
            throw new IllegalArgumentException("O cliente do pedido não pode ser alterado.");
        }

        boolean updated = session.execute(updateStatement.bind(
                pedido.getStatus(),
                CassandraUtils.toInstant(pedido.getDataPedido()),
                pedido.getValorTotal(),
                idCliente,
                idPedido.toHexString())).wasApplied();
        return updated ? pedido : null;
    }

    private static Pedido toPedido(Row row) {
        Pedido pedido = new Pedido();
        pedido.setId(new ObjectId(row.getString("id_pedido")));
        pedido.setIdCliente(row.getUuid("id_cliente"));
        pedido.setStatus(row.getString("status"));
        Instant dataPedido = row.getInstant("data_pedido");
        if (dataPedido != null) {
            pedido.setDataPedido(Date.from(dataPedido));
        }
        pedido.setValorTotal(row.getBigDecimal("valor_total"));
        return pedido;
    }
}
