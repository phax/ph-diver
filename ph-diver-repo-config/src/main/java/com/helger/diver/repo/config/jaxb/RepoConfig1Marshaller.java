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
package com.helger.diver.repo.config.jaxb;

import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.collection.commons.CommonsArrayList;
import com.helger.diver.repo.config.jaxb.v10.ObjectFactory;
import com.helger.diver.repo.config.jaxb.v10.RepoConfigType;
import com.helger.io.resource.ClassPathResource;
import com.helger.jaxb.GenericJAXBMarshaller;

/**
 * JAXB marshaller for {@link RepoConfigType} objects.
 *
 * @author Philip Helger
 * @since 4.3.0
 */
@NotThreadSafe
public class RepoConfig1Marshaller extends GenericJAXBMarshaller <RepoConfigType>
{
  /**
   * The namespace URI of the RepoConfig1 XML data model
   */
  public static final String NAMESPACE_URI = "urn:fdc:com:helger:diver:repoconfig:v1.0";

  /**
   * The XML Schema path to validate against.
   */
  public static final ClassPathResource XSD_RES = new ClassPathResource ("schemas/repoconfig-1.0.xsd",
                                                                         RepoConfig1Marshaller.class.getClassLoader ());

  public RepoConfig1Marshaller ()
  {
    super (RepoConfigType.class, new CommonsArrayList <> (XSD_RES), new ObjectFactory ()::createRepositories);
  }
}
