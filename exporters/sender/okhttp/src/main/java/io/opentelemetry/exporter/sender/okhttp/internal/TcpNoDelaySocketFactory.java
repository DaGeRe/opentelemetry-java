/*
 * Copyright The OpenTelemetry Authors
 * SPDX-License-Identifier: Apache-2.0
 */

package io.opentelemetry.exporter.sender.okhttp.internal;

import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import javax.net.SocketFactory;

/**
 * A {@link SocketFactory} which enables {@code TCP_NODELAY} on all sockets it creates.
 *
 * <p>OkHttp does not disable Nagle's algorithm. Exporters write each request in several chunks;
 * with Nagle's algorithm enabled, a chunk smaller than the maximum segment size is held back until
 * the previous one is acknowledged, which the receiver may delay (e.g., 40 ms with Linux' delayed
 * ACK). This limits an exporter to a few requests per second. grpc-java and the gRPC and HTTP
 * clients of other languages (go, C#, ...) enable {@code TCP_NODELAY} by default.
 *
 * <p>This class is internal and is hence not for public use. Its APIs are unstable and can change
 * at any time.
 */
public final class TcpNoDelaySocketFactory extends SocketFactory {

  private final SocketFactory delegate;

  public TcpNoDelaySocketFactory() {
    this(SocketFactory.getDefault());
  }

  TcpNoDelaySocketFactory(SocketFactory delegate) {
    this.delegate = delegate;
  }

  @Override
  public Socket createSocket() throws IOException {
    return configure(delegate.createSocket());
  }

  @Override
  public Socket createSocket(String host, int port) throws IOException {
    return configure(delegate.createSocket(host, port));
  }

  @Override
  public Socket createSocket(String host, int port, InetAddress localHost, int localPort)
      throws IOException {
    return configure(delegate.createSocket(host, port, localHost, localPort));
  }

  @Override
  public Socket createSocket(InetAddress host, int port) throws IOException {
    return configure(delegate.createSocket(host, port));
  }

  @Override
  public Socket createSocket(InetAddress address, int port, InetAddress localAddress, int localPort)
      throws IOException {
    return configure(delegate.createSocket(address, port, localAddress, localPort));
  }

  private static Socket configure(Socket socket) throws IOException {
    socket.setTcpNoDelay(true);
    return socket;
  }
}
