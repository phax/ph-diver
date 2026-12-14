/*
 * Copyright (C) 2023-2026 Philip Helger (www.helger.com)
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
package com.helger.diver.api.coord;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.Nonempty;
import com.helger.annotation.concurrent.Immutable;
import com.helger.annotation.style.MustImplementEqualsAndHashcode;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.hashcode.HashCodeGenerator;
import com.helger.base.hashcode.IHashCodeGenerator;
import com.helger.base.tostring.ToStringGenerator;
import com.helger.diver.api.settings.DVRValidityHelper;
import com.helger.diver.api.version.DVRPseudoVersionRegistry;
import com.helger.diver.api.version.DVRVersion;
import com.helger.diver.api.version.DVRVersionException;
import com.helger.diver.api.version.IDVRPseudoVersion;

/**
 * The version independent part of a {@link DVRCoordinate}, consisting only of the group ID and the
 * artifact ID. Use the <code>getWithVersion</code> methods to create a {@link DVRCoordinate} from
 * it.
 *
 * @author Philip Helger
 * @since 4.6.0
 */
@Immutable
@MustImplementEqualsAndHashcode
public final class DVRGroupArtifact implements IDVRGroupArtifact
{
  private final String m_sGroupID;
  private final String m_sArtifactID;
  // status vars
  private transient int m_nHashCode = IHashCodeGenerator.ILLEGAL_HASHCODE;

  /**
   * Constructor. All parameters must match the constraints from
   * {@link DVRValidityHelper#isValidCoordinateGroupID(String)} and
   * {@link DVRValidityHelper#isValidCoordinateArtifactID(String)}.
   *
   * @param sGroupID
   *        Group ID. May neither be <code>null</code> nor empty.
   * @param sArtifactID
   *        Artifact ID. May neither be <code>null</code> nor empty.
   */
  public DVRGroupArtifact (@NonNull @Nonempty final String sGroupID, @NonNull @Nonempty final String sArtifactID)
  {
    ValueEnforcer.notEmpty (sGroupID, "GroupID");
    ValueEnforcer.isTrue (() -> DVRValidityHelper.isValidCoordinateGroupID (sGroupID),
                          () -> "GroupID '" + sGroupID + "' is invalid");
    ValueEnforcer.notEmpty (sArtifactID, "ArtifactID");
    ValueEnforcer.isTrue (() -> DVRValidityHelper.isValidCoordinateArtifactID (sArtifactID),
                          () -> "ArtifactID '" + sArtifactID + "' is invalid");
    m_sGroupID = sGroupID;
    m_sArtifactID = sArtifactID;
  }

  @NonNull
  @Nonempty
  public String getGroupID ()
  {
    return m_sGroupID;
  }

  @NonNull
  @Nonempty
  public String getArtifactID ()
  {
    return m_sArtifactID;
  }

  /**
   * Create a {@link DVRCoordinate} from this group ID and artifact ID with the provided version and
   * no classifier.
   *
   * @param aVersion
   *        Version object. May not be <code>null</code>.
   * @return The new {@link DVRCoordinate} and never <code>null</code>.
   */
  @NonNull
  public DVRCoordinate getWithVersion (@NonNull final DVRVersion aVersion)
  {
    return getWithVersion (aVersion, (String) null);
  }

  /**
   * Create a {@link DVRCoordinate} from this group ID and artifact ID with the provided version and
   * classifier.
   *
   * @param aVersion
   *        Version object. May not be <code>null</code>.
   * @param sClassifier
   *        Classifier. May be <code>null</code>.
   * @return The new {@link DVRCoordinate} and never <code>null</code>.
   */
  @NonNull
  public DVRCoordinate getWithVersion (@NonNull final DVRVersion aVersion, @Nullable final String sClassifier)
  {
    ValueEnforcer.notNull (aVersion, "Version");

    return new DVRCoordinate (m_sGroupID, m_sArtifactID, aVersion, sClassifier);
  }

  /**
   * Create a {@link DVRCoordinate} from this group ID and artifact ID with the provided pseudo
   * version and no classifier.
   *
   * @param aPseudoVersion
   *        Pseudo version. May not be <code>null</code>.
   * @return The new {@link DVRCoordinate} and never <code>null</code>.
   */
  @NonNull
  public DVRCoordinate getWithVersion (@NonNull final IDVRPseudoVersion aPseudoVersion)
  {
    ValueEnforcer.notNull (aPseudoVersion, "PseudoVersion");

    return getWithVersion (DVRVersion.of (aPseudoVersion));
  }

  /**
   * Create a {@link DVRCoordinate} from this group ID and artifact ID with the provided version
   * string and no classifier.
   *
   * @param sVersion
   *        Version string. May neither be <code>null</code> nor empty.
   * @return The new {@link DVRCoordinate} and never <code>null</code>.
   * @throws DVRVersionException
   *         if the provided version is invalid
   */
  @NonNull
  public DVRCoordinate getWithVersion (@NonNull @Nonempty final String sVersion) throws DVRVersionException
  {
    return getWithVersion (sVersion, (String) null);
  }

  /**
   * Create a {@link DVRCoordinate} from this group ID and artifact ID with the provided version
   * string and classifier.
   *
   * @param sVersion
   *        Version string. May neither be <code>null</code> nor empty.
   * @param sClassifier
   *        Classifier. May be <code>null</code>.
   * @return The new {@link DVRCoordinate} and never <code>null</code>.
   * @throws DVRVersionException
   *         if the provided version is invalid
   */
  @NonNull
  public DVRCoordinate getWithVersion (@NonNull @Nonempty final String sVersion,
                                       @Nullable final String sClassifier) throws DVRVersionException
  {
    ValueEnforcer.notEmpty (sVersion, "Version");

    return getWithVersion (DVRVersion.parseOrThrow (sVersion), sClassifier);
  }

  /**
   * @return A new {@link DVRCoordinate} with the pseudo version
   *         {@link DVRPseudoVersionRegistry#LATEST} and no classifier. Never <code>null</code>.
   */
  @NonNull
  public DVRCoordinate getWithVersionLatest ()
  {
    return getWithVersion (DVRPseudoVersionRegistry.LATEST);
  }

  /**
   * @return A new {@link DVRCoordinate} with the pseudo version
   *         {@link DVRPseudoVersionRegistry#LATEST_RELEASE} and no classifier. Never
   *         <code>null</code>.
   */
  @NonNull
  public DVRCoordinate getWithVersionLatestRelease ()
  {
    return getWithVersion (DVRPseudoVersionRegistry.LATEST_RELEASE);
  }

  @Override
  public boolean equals (final Object o)
  {
    if (o == this)
      return true;
    if (o == null || !getClass ().equals (o.getClass ()))
      return false;
    final DVRGroupArtifact rhs = (DVRGroupArtifact) o;
    return m_sGroupID.equals (rhs.m_sGroupID) && m_sArtifactID.equals (rhs.m_sArtifactID);
  }

  @Override
  public int hashCode ()
  {
    int ret = m_nHashCode;
    if (ret == IHashCodeGenerator.ILLEGAL_HASHCODE)
    {
      // Cache for improved performance
      ret = m_nHashCode = new HashCodeGenerator (this).append (m_sGroupID).append (m_sArtifactID).getHashCode ();
    }
    return ret;
  }

  @Override
  public String toString ()
  {
    return new ToStringGenerator (null).append ("GroupID", m_sGroupID)
                                       .append ("ArtifactID", m_sArtifactID)
                                       .getToString ();
  }

  /**
   * Create a new {@link DVRGroupArtifact} from the group ID and artifact ID of the provided object.
   *
   * @param aSource
   *        The source to take group ID and artifact ID from, e.g. an {@link IDVRCoordinate}. May
   *        not be <code>null</code>.
   * @return The new {@link DVRGroupArtifact} and never <code>null</code>.
   */
  @NonNull
  public static DVRGroupArtifact of (@NonNull final IDVRGroupArtifact aSource)
  {
    ValueEnforcer.notNull (aSource, "Source");

    if (aSource instanceof final DVRGroupArtifact aGA)
      return aGA;

    return new DVRGroupArtifact (aSource.getGroupID (), aSource.getArtifactID ());
  }
}
