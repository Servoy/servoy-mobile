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

package com.servoy.mobile.client;

import com.google.gwt.core.client.JavaScriptObject;
import com.google.gwt.junit.client.GWTTestCase;
import com.servoy.mobile.client.persistence.FlattenedSolution;
import com.servoy.mobile.client.persistence.Solution;

/**
 * Tests of {@link SolutionI18nProvider}, run as a {@link GWTTestCase} (HtmlUnit) through the {@code gwttest} maven
 * profile: the exported solution is a native JavaScript object (JavaScriptObject.createObject), which does not exist on
 * a plain JVM. The name ends with GwtTest because gwt:test selects its classes by file name.
 */
public class SolutionI18nProviderGwtTest extends GWTTestCase
{
	@Override
	public String getModuleName()
	{
		return "com.servoy.mobile.MobileClientTest";
	}

	private static SolutionI18nProvider createProvider(String locale, String... keysAndValues)
	{
		Solution solution = JavaScriptObject.createObject().cast();
		for (int i = 0; i < keysAndValues.length; i += 2)
		{
			solution.setI18nValue(keysAndValues[i], keysAndValues[i + 1]);
		}
		return new SolutionI18nProvider(new FlattenedSolution(solution), locale);
	}

	public void testPrefixedKeyIsTranslated()
	{
		SolutionI18nProvider provider = createProvider("en", "en.test.button.text", "Hello button", "en.test.other", "Other text");
		assertEquals("i18n:test.button.text must be replaced by its message", "Hello button", provider.getI18NMessageIfPrefixed("i18n:test.button.text"));
		assertEquals("every key is looked up, not only the first one", "Other text", provider.getI18NMessageIfPrefixed("i18n:test.other"));
	}

	public void testTranslationFollowsProviderLocale()
	{
		SolutionI18nProvider provider = createProvider("nl", "nl.test.other", "Andere tekst", "en.test.other", "Other text");
		assertEquals("message of the provider locale must be used", "Andere tekst", provider.getI18NMessageIfPrefixed("i18n:test.other"));
	}

	public void testUnknownKeyGivesBangKeyBang()
	{
		SolutionI18nProvider provider = createProvider("en", "en.test.other", "Other text");
		assertEquals("an unknown key shows !key! like in NGClient", "!does.not.exist!", provider.getI18NMessageIfPrefixed("i18n:does.not.exist"));
	}
}
