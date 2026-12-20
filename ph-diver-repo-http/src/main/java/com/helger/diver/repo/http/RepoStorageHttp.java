/*
 * Copyright (C) 2023-2026 Philip Helger & ecosio
 * philip[at]helger[dot]com
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *         http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.helger.diver.repo.http;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

import org.apache.hc.client5.http.classic.methods.HttpDelete;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.classic.methods.HttpHead;
import org.apache.hc.client5.http.classic.methods.HttpPut;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.io.entity.InputStreamEntity;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.helger.annotation.Nonempty;
import com.helger.annotation.WillNotClose;
import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.base.array.ArrayHelper;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.io.nonblocking.NonBlockingByteArrayInputStream;
import com.helger.base.log.ConditionalLogger;
import com.helger.base.log.LogEscapeHelper;
import com.helger.base.state.ESuccess;
import com.helger.base.tostring.ToStringGenerator;
import com.helger.diver.repo.ERepoDeletable;
import com.helger.diver.repo.ERepoWritable;
import com.helger.diver.repo.IRepoStorage;
import com.helger.diver.repo.IRepoStorageContent;
import com.helger.diver.repo.RepoStorageKey;
import com.helger.diver.repo.RepoStorageType;
import com.helger.diver.repo.impl.AbstractRepoStorageWithToc;
import com.helger.http.CHttp;
import com.helger.httpclient.HttpClientManager;
import com.helger.httpclient.response.ResponseHandlerByteArray;
import com.helger.io.file.FilenameHelper;

/**
 * Base implementation of {@link IRepoStorage} for arbitrary HTTP connections. Supports HTTP GET,
 * HEAD, PUT and DELETE.
 * <p>
 * Note: this class provides <b>no built-in authentication</b>. Any credentials (e.g. Basic auth,
 * bearer tokens) or transport security must be supplied by the caller through the passed
 * {@link HttpClientManager} settings, or per request via the read/write/delete customizers. There
 * is likewise no enforcement of the URL scheme, so <code>http://</code> prefixes are accepted as-is
 * &mdash; use <code>https://</code> for confidentiality and integrity in transit.
 *
 * @author Philip Helger
 */
@NotThreadSafe ("The configuration setters are not synchronised")
public class RepoStorageHttp extends AbstractRepoStorageWithToc <RepoStorageHttp>
{
  private static final Logger LOGGER = LoggerFactory.getLogger (RepoStorageHttp.class);
  private static final ConditionalLogger CONDLOG = new ConditionalLogger (LOGGER);

  protected final HttpClientManager m_aHttpClient;
  protected final String m_sURLPrefix;

  private Consumer <? super HttpHead> m_aHeadCustomizer;
  private Consumer <? super HttpGet> m_aReadCustomizer;
  private Consumer <? super HttpPut> m_aWriteCustomizer;
  private Consumer <? super HttpDelete> m_aDeleteCustomizer;

  public RepoStorageHttp (@NonNull @WillNotClose final HttpClientManager aHttpClient,
                          @NonNull @Nonempty final String sURLPrefix,
                          @NonNull @Nonempty final String sID,
                          @NonNull final ERepoWritable eWriteEnabled,
                          @NonNull final ERepoDeletable eDeleteEnabled)
  {
    super (RepoStorageType.HTTP, sID, eWriteEnabled, eDeleteEnabled);
    ValueEnforcer.notNull (aHttpClient, "HttpClient");
    ValueEnforcer.notEmpty (sURLPrefix, "URLPrefix");
    m_aHttpClient = aHttpClient;
    m_sURLPrefix = sURLPrefix;
  }

  /**
   * @return <code>true</code> if logging is disabled, <code>false</code> if it is enabled.
   * @since 4.0.0
   */
  public static boolean isSilentMode ()
  {
    return CONDLOG.isDisabled ();
  }

  /**
   * Enable or disable certain regular log messages.
   *
   * @param bSilentMode
   *        <code>true</code> to disable logging, <code>false</code> to enable logging
   * @return The previous value of the silent mode.
   * @since 4.0.0
   */
  public static boolean setSilentMode (final boolean bSilentMode)
  {
    return !CONDLOG.setEnabled (!bSilentMode);
  }

  /**
   * @return The customizer applied to the HTTP HEAD requests of {@link #exists(RepoStorageKey)}.
   *         May be <code>null</code>.
   * @since 4.4.0
   */
  @Nullable
  public final Consumer <? super HttpHead> getHeadCustomizer ()
  {
    return m_aHeadCustomizer;
  }

  /**
   * Set the customizer applied to the HTTP HEAD requests of {@link #exists(RepoStorageKey)}, e.g.
   * to add authentication headers. If HEAD is not supported by the server, the existence check
   * falls back to a read, which uses the read customizer.
   *
   * @param aHeadCustomizer
   *        The customizer to use. May be <code>null</code>.
   * @return this for chaining
   * @since 4.4.0
   */
  @NonNull
  public final RepoStorageHttp setHeadCustomizer (@Nullable final Consumer <? super HttpHead> aHeadCustomizer)
  {
    m_aHeadCustomizer = aHeadCustomizer;
    return this;
  }

  @Nullable
  public final Consumer <? super HttpGet> getReadCusomizer ()
  {
    return m_aReadCustomizer;
  }

  @NonNull
  public final RepoStorageHttp setReadCusomizer (@Nullable final Consumer <? super HttpGet> aReadCustomizer)
  {
    m_aReadCustomizer = aReadCustomizer;
    return this;
  }

  @Nullable
  public final Consumer <? super HttpPut> getWriteCusomizer ()
  {
    return m_aWriteCustomizer;
  }

  @NonNull
  public final RepoStorageHttp setWriteCusomizer (@Nullable final Consumer <? super HttpPut> aWriteCustomizer)
  {
    m_aWriteCustomizer = aWriteCustomizer;
    return this;
  }

  @Nullable
  public final Consumer <? super HttpDelete> getDeleteCusomizer ()
  {
    return m_aDeleteCustomizer;
  }

  @NonNull
  public final RepoStorageHttp setDeleteCusomizer (@Nullable final Consumer <? super HttpDelete> aDeleteCustomizer)
  {
    m_aDeleteCustomizer = aDeleteCustomizer;
    return this;
  }

  public boolean exists (@NonNull final RepoStorageKey aKey)
  {
    ValueEnforcer.notNull (aKey, "Key");

    final String sURL = FilenameHelper.getCleanConcatenatedUrlPath (m_sURLPrefix, aKey.getPath ());
    CONDLOG.info (() -> "Checking for existence on HTTP '" + sURL + "'");

    try
    {
      // Prefer HTTP HEAD to avoid downloading the whole payload just to check
      // for existence
      final HttpHead aHead = new HttpHead (sURL);
      if (m_aHeadCustomizer != null)
        m_aHeadCustomizer.accept (aHead);
      final int nStatusCode = m_aHttpClient.execute (aHead, aHttpResponse -> Integer.valueOf (aHttpResponse.getCode ()))
                                           .intValue ();

      // If the server does not support HEAD, fall back to a full read
      if (nStatusCode == CHttp.HTTP_METHOD_NOT_ALLOWED || nStatusCode == CHttp.HTTP_NOT_IMPLEMENTED)
      {
        CONDLOG.info (() -> "HTTP HEAD is not supported by '" +
                            sURL +
                            "' (HTTP " +
                            nStatusCode +
                            "); falling back to GET");
        return read (aKey) != null;
      }

      final boolean bExists = nStatusCode >= 200 && nStatusCode < 300;
      CONDLOG.info (() -> (bExists ? "Found" : "Did not find") + " on HTTP '" + sURL + "'");
      return bExists;
    }
    catch (final IOException ex)
    {
      CONDLOG.warn (() -> "Failed to check for existence on HTTP '" +
                          sURL +
                          "': " +
                          LogEscapeHelper.getEscaped (ex.getMessage ()));
      return false;
    }
  }

  @Override
  @Nullable
  protected InputStream getInputStream (@NonNull final RepoStorageKey aKey)
  {
    final String sURL = FilenameHelper.getCleanConcatenatedUrlPath (m_sURLPrefix, aKey.getPath ());
    CONDLOG.info (() -> "Reading from HTTP '" + sURL + "'");

    try
    {
      final HttpGet aGet = new HttpGet (sURL);
      if (m_aReadCustomizer != null)
      {
        if (LOGGER.isDebugEnabled ())
          LOGGER.debug ("Now customizing HttpGet");
        m_aReadCustomizer.accept (aGet);
      }

      final byte [] aResponse = m_aHttpClient.execute (aGet, new ResponseHandlerByteArray ());

      CONDLOG.info (() -> "Found on HTTP '" + sURL + "' for " + ArrayHelper.getSize (aResponse) + " bytes");
      return new NonBlockingByteArrayInputStream (aResponse);
    }
    catch (final IOException ex)
    {
      CONDLOG.warn (() -> "Failed to read from HTTP '" +
                          sURL +
                          "': " +
                          LogEscapeHelper.getEscaped (ex.getMessage ()));
      return null;
    }
  }

  @Override
  @NonNull
  protected ESuccess writeObject (@NonNull final RepoStorageKey aKey, @NonNull final IRepoStorageContent aContent)
  {
    final String sURL = FilenameHelper.getCleanConcatenatedUrlPath (m_sURLPrefix, aKey.getPath ());
    CONDLOG.info (() -> "Writing to HTTP '" + sURL + "'");

    try
    {
      final HttpPut aPut = new HttpPut (sURL);
      aPut.setEntity (new InputStreamEntity (aContent.getBufferedInputStream (),
                                             aContent.getLength (),
                                             ContentType.APPLICATION_OCTET_STREAM));
      if (m_aWriteCustomizer != null)
      {
        if (LOGGER.isDebugEnabled ())
          LOGGER.debug ("Now customizing HttpPut");
        m_aWriteCustomizer.accept (aPut);
      }

      final byte [] aResponse = m_aHttpClient.execute (aPut, new ResponseHandlerByteArray ());
      if (LOGGER.isDebugEnabled ())
        LOGGER.debug ("HTTP PUT result: " +
                      (aResponse == null ? null
                                         : LogEscapeHelper.getEscaped (new String (aResponse,
                                                                                   StandardCharsets.UTF_8))));
      // Ignore the response
    }
    catch (final IOException ex)
    {
      CONDLOG.warn (() -> "Failed to write to HTTP '" +
                          sURL +
                          "': " +
                          LogEscapeHelper.getEscaped (ex.getMessage ()));
      return ESuccess.FAILURE;
    }

    CONDLOG.info (() -> "Successfully wrote to HTTP '" + sURL + "'");
    return ESuccess.SUCCESS;
  }

  @Override
  @NonNull
  protected ESuccess deleteObject (@NonNull final RepoStorageKey aKey)
  {
    final String sURL = FilenameHelper.getCleanConcatenatedUrlPath (m_sURLPrefix, aKey.getPath ());
    CONDLOG.info (() -> "Deleting from HTTP '" + sURL + "'");

    try
    {
      final HttpDelete aDelete = new HttpDelete (sURL);
      if (m_aDeleteCustomizer != null)
      {
        if (LOGGER.isDebugEnabled ())
          LOGGER.debug ("Now customizing HttpDelete");
        m_aDeleteCustomizer.accept (aDelete);
      }

      final byte [] aResponse = m_aHttpClient.execute (aDelete, new ResponseHandlerByteArray ());
      if (LOGGER.isDebugEnabled ())
        LOGGER.debug ("HTTP DELETE result: " +
                      (aResponse == null ? null
                                         : LogEscapeHelper.getEscaped (new String (aResponse,
                                                                                   StandardCharsets.UTF_8))));
      // Ignore the response
    }
    catch (final IOException ex)
    {
      CONDLOG.warn (() -> "Failed to delete from HTTP '" +
                          sURL +
                          "': " +
                          LogEscapeHelper.getEscaped (ex.getMessage ()));
      return ESuccess.FAILURE;
    }

    CONDLOG.info (() -> "Successfully deleted from HTTP '" + sURL + "'");
    return ESuccess.SUCCESS;
  }

  @Override
  public String toString ()
  {
    return ToStringGenerator.getDerived (super.toString ())
                            .append ("HttpClient", m_aHttpClient)
                            .append ("UrlPrefix", m_sURLPrefix)
                            .append ("ReadCustomizer", m_aReadCustomizer)
                            .append ("WriteCustomizer", m_aWriteCustomizer)
                            .append ("DeleteCustomizer", m_aDeleteCustomizer)
                            .getToString ();
  }
}
