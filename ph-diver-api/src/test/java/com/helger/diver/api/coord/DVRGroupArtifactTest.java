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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.fail;

import org.junit.Test;

import com.helger.diver.api.version.DVRPseudoVersionRegistry;
import com.helger.diver.api.version.DVRVersion;
import com.helger.diver.api.version.DVRVersionException;
import com.helger.unittest.support.TestHelper;

/**
 * Test class for class {@link DVRGroupArtifact}.
 *
 * @author Philip Helger
 */
public final class DVRGroupArtifactTest
{
  @Test
  public void testBasic ()
  {
    final DVRGroupArtifact aGA = new DVRGroupArtifact ("com.helger", "phive");
    assertEquals ("com.helger", aGA.getGroupID ());
    assertEquals ("phive", aGA.getArtifactID ());
    TestHelper.testEqualsImplementationWithEqualContentObject (aGA, new DVRGroupArtifact ("com.helger", "phive"));
    TestHelper.testEqualsImplementationWithDifferentContentObject (aGA, new DVRGroupArtifact ("com.holger", "phive"));
    TestHelper.testEqualsImplementationWithDifferentContentObject (aGA,
                                                                   new DVRGroupArtifact ("com.helger", "phivengine"));
  }

  @Test
  public void testInvalid ()
  {
    try
    {
      new DVRGroupArtifact ("", "phive");
      fail ();
    }
    catch (final IllegalArgumentException ex)
    {
      // expected
    }
    try
    {
      new DVRGroupArtifact ("com.helger", "");
      fail ();
    }
    catch (final IllegalArgumentException ex)
    {
      // expected
    }
    try
    {
      new DVRGroupArtifact ("com:helger", "phive");
      fail ();
    }
    catch (final IllegalArgumentException ex)
    {
      // expected
    }
  }

  @Test
  public void testGetWithVersion () throws DVRVersionException
  {
    final DVRGroupArtifact aGA = new DVRGroupArtifact ("com.helger", "phive");

    final DVRCoordinate aCoord = aGA.getWithVersion (DVRVersion.parseOrThrow ("3.0.0"));
    assertEquals (DVRCoordinate.create ("com.helger", "phive", "3.0.0"), aCoord);
    assertNull (aCoord.getClassifier ());

    assertEquals (DVRCoordinate.create ("com.helger", "phive", "3.0.0", "src"),
                  aGA.getWithVersion (DVRVersion.parseOrThrow ("3.0.0"), "src"));
    assertEquals (aCoord, aGA.getWithVersion ("3.0.0"));
    assertEquals (DVRCoordinate.create ("com.helger", "phive", "3.0.0", "src"), aGA.getWithVersion ("3.0.0", "src"));
    assertEquals (DVRCoordinate.create ("com.helger", "phive", "latest"), aGA.getWithVersionLatest ());
    assertEquals (DVRCoordinate.create ("com.helger", "phive", "latest-release"), aGA.getWithVersionLatestRelease ());
    assertEquals (aGA.getWithVersionLatest (), aGA.getWithVersion (DVRPseudoVersionRegistry.LATEST));

    try
    {
      aGA.getWithVersion ("0.09.5");
      fail ();
    }
    catch (final DVRVersionException ex)
    {
      // expected
    }
  }

  @Test
  public void testOf () throws DVRVersionException
  {
    final DVRCoordinate aCoord = DVRCoordinate.create ("com.helger", "phive", "3.0.0", "src");
    final DVRGroupArtifact aGA = DVRGroupArtifact.of (aCoord);
    assertEquals (new DVRGroupArtifact ("com.helger", "phive"), aGA);
    assertSame (aGA, DVRGroupArtifact.of (aGA));

    // Round trip
    assertEquals (aCoord, aGA.getWithVersion (aCoord.getVersionObj (), aCoord.getClassifier ()));
  }
}
