/**
 * The CIP4 Software License, Version 1.0
 *
 * Copyright (c) 2001-2025 The International Cooperation for the Integration of Processes in Prepress, Press and Postpress (CIP4). All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this list of conditions and the following disclaimer.
 *
 * 2. Redistributions in binary form must reproduce the above copyright notice, this list of conditions and the following disclaimer in the documentation and/or other materials provided with the
 * distribution.
 *
 * 3. The end-user documentation included with the redistribution, if any, must include the following acknowledgment: "This product includes software developed by the The International Cooperation for
 * the Integration of Processes in Prepress, Press and Postpress (www.cip4.org)" Alternately, this acknowledgment may appear in the software itself, if and wherever such third-party acknowledgments
 * normally appear.
 *
 * 4. The names "CIP4" and "The International Cooperation for the Integration of Processes in Prepress, Press and Postpress" must not be used to endorse or promote products derived from this software
 * without prior written permission. For written permission, please contact info@cip4.org.
 *
 * 5. Products derived from this software may not be called "CIP4", nor may "CIP4" appear in their name, without prior written permission of the CIP4 organization
 *
 * Usage of this software in commercial products is subject to restrictions. For details please consult info@cip4.org.
 *
 * THIS SOFTWARE IS PROVIDED ``AS IS'' AND ANY EXPRESSED OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE INTERNATIONAL COOPERATION FOR THE INTEGRATION OF PROCESSES IN PREPRESS, PRESS AND POSTPRESS OR ITS CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL,
 * SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
 * ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY
 * OF SUCH DAMAGE. ====================================================================
 *
 * This software consists of voluntary contributions made by many individuals on behalf of the The International Cooperation for the Integration of Processes in Prepress, Press and Postpress and was
 * originally based on software copyright (c) 1999-2001, Heidelberger Druckmaschinen AG copyright (c) 1999-2001, Agfa-Gevaert N.V.
 *
 * For more information on The International Cooperation for the Integration of Processes in Prepress, Press and Postpress , please see <http://www.cip4.org/>.
 *
 *
 */
package org.cip4.jdflib.util;


import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;

import org.cip4.jdflib.JDFTestCaseBase;
import org.cip4.jdflib.core.JDFCoreConstants;
import org.cip4.jdflib.datatypes.JDFAttributeMap;
import org.junit.jupiter.api.Test;

/**
 * JUnit test case for PlatformUtil class.
 *
 * @author Stefan Meißner, CIP4
 *         01.09.2009
 */
class PlatformUtilTest extends JDFTestCaseBase
{

	private static final Log log = LogFactory.getLog(PlatformUtilTest.class);


	/**
	 * Test method for {@link org.cip4.jdflib.util.PlatformUtil#isWindows()}.
	 */
	@Test
	void testIsWindows()
	{
		assertEquals(JDFCoreConstants.BACK_SLASH.equals(File.separator), PlatformUtil.isWindows(), "Return value is not windows.");
	}

	/**
	 * Test method for {@link org.cip4.jdflib.util.PlatformUtil#isWindows()}.
	 */
	@Test
	void testGetProperty()
	{
		System.setProperty("foo.bar", "");
		assertNull(PlatformUtil.getProperty("foo.bar"));
		System.setProperty("foo.bar", "fnarf");
		assertEquals("fnarf", PlatformUtil.getProperty("foo.bar"));
		System.setProperty("foo.bar", "");
	}

	/**
	 * Test method for {@link org.cip4.jdflib.util.PlatformUtil#isWindows()}.
	 */
	@Test
	void testGetPropertyDef()
	{
		System.setProperty("foo.bar", "");
		assertEquals("a", PlatformUtil.getProperty("foo.bar", "a"));
		assertEquals(null, PlatformUtil.getProperty("foo.bar", null));
		System.setProperty("foo.bar", "fnarf");
		assertEquals("fnarf", PlatformUtil.getProperty("foo.bar", "a"));
		System.setProperty("foo.bar", "");
	}

	/**
	 * Test method for {@link org.cip4.jdflib.util.PlatformUtil#isWindows()}.
	 */
	@Test
	void testGetJavaVersion()
	{
		log.info(PlatformUtil.getJavaVersion());
		assertNotNull(PlatformUtil.getJavaVersion());
	}

	/**
	 * Test method for {@link org.cip4.jdflib.util.PlatformUtil#isWindows()}.
	 */
	@Test
	void testGetMap()
	{
		final JDFAttributeMap m = PlatformUtil.listProperties(true, true);
		for (final String key : m.keySet())
		{
			assertTrue(PlatformUtil.hasProperty(key));
		}
		final JDFAttributeMap m1 = PlatformUtil.listProperties(true, false);
		for (final String key : m1.keySet())
		{
			assertTrue(PlatformUtil.hasProperty(key));
		}
		final JDFAttributeMap m2 = PlatformUtil.listProperties(true, false);
		for (final String key : m2.keySet())
		{
			assertTrue(PlatformUtil.hasProperty(key));
		}

	}

	/**
	 * Test method for {@link org.cip4.jdflib.util.PlatformUtil#isWindows()}.
	 */
	@Test
	void testHasProperty()
	{
		System.setProperty("foo.bar", "");
		assertFalse(PlatformUtil.hasProperty("foo.bar"));
		System.setProperty("foo.bar", "fnarf");
		assertTrue(PlatformUtil.hasProperty("foo.bar"));
		System.setProperty("foo.bar", "");
	}

	/**
	 * Test method for {@link org.cip4.jdflib.util.PlatformUtil#getConnectionTimeout()}.
	 *
	 * @deprecated
	 */
	@Deprecated
	@Test
	void testGetConnectionTimeout()
	{
		assertEquals(PlatformUtil.DEFAULT_CONNECTION_TIMEOUT, PlatformUtil.getConnectionTimeout(), "ConnectionTimeout value is wrong.");
	}

}
