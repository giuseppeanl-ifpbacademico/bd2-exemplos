package com.ads.bd2.cassandra.dao;

import java.net.InetSocketAddress;
import java.time.Instant;
import java.util.Date;

import com.datastax.oss.driver.api.core.CqlSession;

/**
 * Fornece a sessão Cassandra compartilhada pela aplicação.
 */
public final class CassandraUtils {
    private static final String HOST = "localhost";
    private static final int PORT = 9042;
    private static final String LOCAL_DATACENTER = "datacenter1";
    public static final String KEYSPACE_NAME = "bd2";
    private static volatile CqlSession session;

    private CassandraUtils() {
    }

    /**
     * Retorna a sessão Cassandra compartilhada, criada sob demanda.
     *
     * @return sessão Cassandra única para a aplicação
     */
    public static CqlSession getSession() {
        if (session == null) {
            synchronized (CassandraUtils.class) {
                if (session == null) {
                    session = createSession();
                }
            }
        }
        return session;
    }

    /**
     * Converte {@link Date}, usado pelo modelo, para {@link Instant}, usado pelo
     * driver no tipo CQL {@code timestamp}. Cassandra armazena esse tipo em
     * milissegundos desde a época Unix, a mesma precisão de {@code Date}.
     *
     * @param date data a converter, ou {@code null}
     * @return o instante correspondente, ou {@code null} quando a data for nula
     */
    static Instant toInstant(Date date) {
        return date == null ? null : date.toInstant();
    }

    private static CqlSession createSession() {
        CqlSession session = CqlSession.builder()
                .addContactPoint(new InetSocketAddress(HOST, PORT))
                .withLocalDatacenter(LOCAL_DATACENTER)
                .build();


        session.execute("CREATE KEYSPACE IF NOT EXISTS " + CassandraUtils.KEYSPACE_NAME
                + " WITH replication = {'class': 'SimpleStrategy', 'replication_factor': 1}");
        return session;
    }
}
