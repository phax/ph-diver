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
package com.helger.diver.api.version;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import org.junit.Test;

import com.helger.unittest.support.TestHelper;

/**
 * Test class for class {@link DVRPseudoVersion}.
 *
 * @author Philip Helger
 */
public final class DVRPseudoVersionTest
{
  @Test
  public void testBasic ()
  {
    final DVRPseudoVersion aPV = new DVRPseudoVersion ("oldest", DVRPseudoVersionRegistry.OLDEST);
    assertEquals ("oldest", aPV.getID ());
    assertSame (DVRPseudoVersionRegistry.OLDEST, aPV.getPseudoVersionComparable ());

    TestHelper.testDefaultImplementationWithEqualContentObject (aPV,
                                                               new DVRPseudoVersion ("oldest",
                                                                                     DVRPseudoVersionRegistry.LATEST));
    TestHelper.testDefaultImplementationWithDifferentContentObject (aPV,
                                                                   new DVRPseudoVersion ("latest",
                                                                                         DVRPseudoVersionRegistry.OLDEST));
  }
}
