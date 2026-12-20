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
package com.helger.diver.repo;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.style.ReturnsMutableCopy;

/**
 * Defines an abstract way to read from a chain of repositories.
 *
 * @author Philip Helger
 */
public interface IRepoStorageBase
{
  /**
   * Test if the provided key is present or not.
   *
   * @param aKey
   *        The key to check for existence. May not be <code>null</code>.
   * @return <code>true</code> if it exists, <code>false</code> if not.
   */
  boolean exists (@NonNull RepoStorageKey aKey);

  /**
   * Read the provided key from the underlying storage.
   *
   * @param aKey
   *        The key to read. May not be <code>null</code>.
   * @return <code>null</code> if the provided key does not exist.
   */
  @Nullable
  IRepoStorageReadItem read (@NonNull RepoStorageKey aKey);

  /**
   * Read only the stored hash value of the provided key from the underlying storage, without reading
   * the content itself. The hash value is read independently of any "verify hash on read" setting.
   *
   * @param aKey
   *        The key of the content to read the hash value for. This is the key of the content itself,
   *        not the key of the hash value. May not be <code>null</code>.
   * @return The decoded hash value bytes or <code>null</code> if no hash value is stored for the
   *         provided key.
   * @since 4.5.0
   */
  @Nullable
  @ReturnsMutableCopy
  byte [] readHashValue (@NonNull RepoStorageKey aKey);
}
