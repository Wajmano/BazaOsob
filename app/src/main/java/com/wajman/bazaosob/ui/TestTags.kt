package com.wajman.bazaosob.ui

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId

/**
 * Udostępnia testTag jako resource-id, dzięki czemu widzą go uiautomator i Appium.
 * Okna dialogowe są osobnymi oknami, więc potrzebują tego osobno.
 */
@OptIn(ExperimentalComposeUiApi::class)
fun Modifier.exposeTestTags(): Modifier = semantics { testTagsAsResourceId = true }
