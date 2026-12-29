/*
 This file belongs to the Servoy development and deployment environment, Copyright (C) 1997-2026 Servoy BV

 This program is free software; you can redistribute it and/or modify it under
 the terms of the GNU Affero General Public License as published by the Free
 Software Foundation; either version 3 of the License, or (at your option) any
 later version.

 This program is distributed in the hope that it will be useful, but WITHOUT
 ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS
 FOR A PARTICULAR PURPOSE. See the GNU Affero General Public License for more details.

 You should have received a copy of the GNU Affero General Public License along
 with this program; if not, see http://www.gnu.org/licenses or write to the Free
 Software Foundation,Inc., 51 Franklin Street, Fifth Floor, Boston, MA 02110-1301
*/

package com.servoy.mobile.client.properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.servoy.mobile.client.MobileClient;
import com.servoy.mobile.client.SolutionI18nProvider;

/**
 * Unit tests for {@link TagStringConvertor}, plain JUnit on the JVM: the converter only asks the i18n provider of the
 * client, so both are mocks. The translation itself (locale, unknown key) is tested in SolutionI18nProviderGwtTest.
 */
public class TagStringConvertorTest
{
	private MobileClient client;
	private SolutionI18nProvider provider;
	private TagStringConvertor convertor;

	@BeforeEach
	public void setUp()
	{
		client = mock(MobileClient.class);
		provider = mock(SolutionI18nProvider.class);
		when(client.getI18nProvider()).thenReturn(provider);
		convertor = new TagStringConvertor(client);
	}

	/** The component and the property type are null: the service argument path (MobileClient.convertValueForType) passes a null component. */
	private static Object forClient(TagStringConvertor convertor, Object value)
	{
		return convertor.convertForClient(value, null, null);
	}

	@Test
	public void aLeadingPrefixIsTranslatedByTheProvider()
	{
		when(provider.getI18NMessageIfPrefixed("i18n:test.button.text")).thenReturn("Hello button");
		when(provider.getI18NMessageIfPrefixed("i18n:test.other")).thenReturn("Other text");

		assertEquals("Hello button", forClient(convertor, "i18n:test.button.text"));
		assertEquals("Other text", forClient(convertor, "i18n:test.other"));
	}

	@Test
	public void textWithoutPrefixIsUnchangedAndNeverAsksTheProvider()
	{
		assertEquals("Plain text", forClient(convertor, "Plain text"));
		assertEquals("", forClient(convertor, ""));

		verifyNoInteractions(provider);
	}

	@Test
	public void nonStringValuesAreUnchanged()
	{
		Integer number = Integer.valueOf(42);
		Object other = new Object();

		assertSame(number, forClient(convertor, number));
		assertSame(Boolean.TRUE, forClient(convertor, Boolean.TRUE));
		assertSame(other, forClient(convertor, other));
		assertNull(forClient(convertor, null));

		verifyNoInteractions(provider);
	}

	@Test
	public void aPrefixThatIsNotAtTheStartIsNotTranslated()
	{
		assertEquals("abc i18n:test.other", forClient(convertor, "abc i18n:test.other"));
		assertEquals("%%i18n:test.other%%", forClient(convertor, "%%i18n:test.other%%"));
		assertEquals("Hello %%i18n:test.other%%", forClient(convertor, "Hello %%i18n:test.other%%"));
		assertEquals(" i18n:test.other", forClient(convertor, " i18n:test.other"));

		verifyNoInteractions(provider);
	}

	@Test
	public void thePrefixIsCaseSensitive()
	{
		assertEquals("I18N:test.other", forClient(convertor, "I18N:test.other"));

		verifyNoInteractions(provider);
	}

	@Test
	public void valuesFromTheClientAreReturnedAsTheyAre()
	{
		Integer number = Integer.valueOf(7);

		assertEquals("typed by user", convertor.convertFromClient("text", "typed by user", null, null));
		assertEquals("i18n:test.other", convertor.convertFromClient("text", "i18n:test.other", null, null));
		assertEquals("", convertor.convertFromClient("text", "", null, null));
		assertSame(number, convertor.convertFromClient("text", number, null, null));
		assertNull(convertor.convertFromClient("text", null, null, null));

		verifyNoInteractions(provider);
	}

	@Test
	public void theProviderIsReadAtConversionTime()
	{
		// the real client registers its converters before the i18n provider exists
		when(client.getI18nProvider()).thenReturn(null);
		assertEquals("Plain text", forClient(convertor, "Plain text"));
		assertNull(forClient(convertor, null));

		when(provider.getI18NMessageIfPrefixed("i18n:test.other")).thenReturn("Other text");
		when(client.getI18nProvider()).thenReturn(provider);
		assertEquals("Other text", forClient(convertor, "i18n:test.other"));

		SolutionI18nProvider replacement = mock(SolutionI18nProvider.class);
		when(replacement.getI18NMessageIfPrefixed("i18n:test.other")).thenReturn("Replaced text");
		when(client.getI18nProvider()).thenReturn(replacement);
		assertEquals("Replaced text", forClient(convertor, "i18n:test.other"));
		verify(provider).getI18NMessageIfPrefixed("i18n:test.other");
	}
}
