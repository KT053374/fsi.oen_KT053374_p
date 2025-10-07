package com.cerner.fsi.oen.millennium.common.jdbc;

import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.util.logging.Logger;

import javax.sql.DataSource;

import com.cerner.system.jdbc.JDBCException;
import com.cerner.system.jdbc.metadriver.DataSourceDescriptor;
import com.cerner.system.jdbc.metadriver.DataSourceRegistry;
import com.cerner.system.jdbc.metadriver.MetaDriverManager;

public class ConnectionManagerProxyDataSource implements DataSource
{
   private final Class<?> ownerClass;

   private final String sourceName;

   private PrintWriter logWriter;

   public ConnectionManagerProxyDataSource(Class<?> ownerClass, String sourceName)
   {
      this.ownerClass = ownerClass;
      this.sourceName = sourceName;
   }

   public ConnectionManagerProxyDataSource(String sourceName)
   {
      this(ConnectionManagerProxyDataSource.class, sourceName);
   }

   /*
    * (non-Javadoc)
    * 
    * @see javax.sql.DataSource#getConnection()
    */
   @Override
   public Connection getConnection() throws SQLException
   {
      DataSourceDescriptor descriptor = getDescriptor(sourceName, ownerClass.getClassLoader());

      Connection connection = MetaDriverManager.getManager().createInstrumented(descriptor, ownerClass);

      return connection;
   }

   /*
    * (non-Javadoc)
    * 
    * @see javax.sql.DataSource#getConnection(java.lang.String, java.lang.String)
    */
   @Override
   public Connection getConnection(String username, String password) throws SQLException
   {
      throw new SQLFeatureNotSupportedException();
   }

   /*
    * (non-Javadoc)
    * 
    * @see java.sql.Wrapper#unwrap(java.lang.Class)
    */
   @Override
   public <T> T unwrap(Class<T> iface) throws SQLException
   {
      throw new SQLFeatureNotSupportedException();
   }

   /*
    * (non-Javadoc)
    * 
    * @see java.sql.Wrapper#isWrapperFor(java.lang.Class)
    */
   @Override
   public boolean isWrapperFor(Class<?> iface) throws SQLException
   {
      throw new SQLFeatureNotSupportedException();
   }

   /*
    * (non-Javadoc)
    * 
    * @see javax.sql.CommonDataSource#getLogWriter()
    */
   @Override
   public PrintWriter getLogWriter() throws SQLException
   {
      return logWriter;
   }

   /*
    * (non-Javadoc)
    * 
    * @see javax.sql.CommonDataSource#setLogWriter(java.io.PrintWriter)
    */
   @Override
   public void setLogWriter(PrintWriter out) throws SQLException
   {
      this.logWriter = out;
   }

   /*
    * (non-Javadoc)
    * 
    * @see javax.sql.CommonDataSource#setLoginTimeout(int)
    */
   @Override
   public void setLoginTimeout(int seconds) throws SQLException
   {
      throw new SQLFeatureNotSupportedException();
   }

   /*
    * (non-Javadoc)
    * 
    * @see javax.sql.CommonDataSource#getLoginTimeout()
    */
   @Override
   public int getLoginTimeout() throws SQLException
   {
      throw new SQLFeatureNotSupportedException();
   }
   
   public Logger getParentLogger() throws SQLFeatureNotSupportedException
   {
      throw new SQLFeatureNotSupportedException();
   }

   /*
    * Taken from com.cerner.system.jdbc.metadriver.config.registry.RegistryConfigurator. Don't want to lookup JNDI from this point
    * as it could result in an infinite loop as this proxy does a recursive lookup on itself.
    */
   public static DataSourceDescriptor getDescriptor(String name, ClassLoader classLoader)
   {
      final DataSourceRegistry registry = DataSourceRegistry.getRegistry(classLoader);
      DataSourceDescriptor descriptor = registry.lookup(name);

      if (descriptor == null)
      {
         throw new JDBCException("Data source not configured: " + name);
      }

      return descriptor;
   }

}
