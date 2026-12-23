/*
 * The CIP4 Software License, Version 1.0
 *
 *
 * Copyright (c) 2001-2023 The International Cooperation for the Integration of Processes in Prepress, Press and Postpress (CIP4). All rights reserved.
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
 * 04022005 VF initial version
 */
/*
 * Created on Aug 26, 2004
 *
 * To change the template for this generated file go to Window - Preferences - Java - Code Generation - Code and Comments
 */
package org.cip4.jdflib.util.hotfolder;


import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;

import org.cip4.jdflib.JDFTestCaseBase;
import org.cip4.jdflib.core.JDFDoc;
import org.cip4.jdflib.core.VElement;
import org.cip4.jdflib.jmf.JDFJMF;
import org.cip4.jdflib.jmf.JDFMessage;
import org.cip4.jdflib.util.FileUtil;
import org.cip4.jdflib.util.ThreadUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * @author Rainer
 *
 *         To change the template for this generated type comment go to Window - Preferences - Java - Code Generation - Code and Comments
 */
class QueueHotFolderTest extends JDFTestCaseBase
{

	private static final Log log = LogFactory.getLog(QueueHotFolderTest.class);

	private File theHF;
	private File theStorage;
	QueueHotFolder hf;
	JDFDoc doc = null;

	protected class MyListener implements QueueHotFolderListener
	{
		protected VElement vJMF = new VElement();

		/*
		 * (non-Javadoc)
		 *
		 * @see org.cip4.jdflib.util.QueueHotFolderListener#submitted(org.cip4.jdflib .jmf.JDFJMF)
		 */
		@Override
		public boolean submitted(final JDFJMF submissionJMF)
		{
			vJMF.add(submissionJMF);
			return true;
		}
	}

	@Override
	@BeforeEach
	public void setUp() throws Exception
	{
		sequential.lock();
		super.setUp();
		theHF = new File(sm_dirTestDataTemp + File.separator + "QHFTest");
		theStorage = new File(sm_dirTestDataTemp + File.separator + "QHFStore");
		FileUtil.deleteAll(theHF);
		theHF.mkdirs();
		FileUtil.deleteAll(theStorage);
		theStorage.mkdirs();
		HotFolder.setDefaultStabilizeTime(123);
		doc = new JDFDoc("JDF");

	}

	/**
	 * @throws Exception
	 */
	@Test
	public synchronized void testSubmitSingleFile() throws Exception
	{
		final MyListener myListener = new MyListener();
		final File file = new File(theHF + File.separator + "f1.jdf");

		doc.write2File(file, 2, false);
		assertTrue(file.exists());
		assertNull(FileUtil.listFilesWithExtension(theStorage, null));
		hf = new QueueHotFolder(theHF, theStorage, null, myListener, null);
		for (int i = 0; i < 2000; i++)
		{
			if (!file.exists())
			{
				break;
			}
			log.info("Waiting " + i);
			ThreadUtil.sleep(10);
		}
		assertFalse(file.exists());
		for (int i = 0; i < 123; i++)
		{
			if (myListener.vJMF.size() == 1)
			{
				break;
			}
			ThreadUtil.sleep(10);
		}
		assertNull(FileUtil.listFilesWithExtension(theStorage, null));
		assertEquals(myListener.vJMF.size(), 1);
		final JDFJMF elementAt = (JDFJMF) myListener.vJMF.elementAt(0);
		assertEquals(elementAt.getCommand(0).getEnumType(), JDFMessage.EnumType.SubmitQueueEntry);
		assertTrue(elementAt.getCommand(0).getQueueSubmissionParams(0).getURL().endsWith(".jdf"));
	}

	/**
	 * @throws Exception
	 */
	@Test
	public synchronized void testOKFile() throws Exception
	{
		final MyListener myListener = new MyListener();
		final File file = new File(theHF + File.separator + "f1.jdf");

		doc.write2File(file);
		assertTrue(file.exists());

		assertNull(FileUtil.listFilesWithExtension(theStorage, null));
		hf = new QueueHotFolder(theHF, theStorage, null, myListener, null);
		hf.setOKStorage(new File("ok"));
		for (int i = 0; i < 2000; i++)
		{
			if (!file.exists())
			{
				break;
			}
			log.info("Waiting " + i);
			ThreadUtil.sleep(10);
		}
		assertFalse(file.exists());
		for (int i = 0; i < 2000; i++)
		{
			if (FileUtil.listFilesWithExtension(FileUtil.getFileInDirectory(theHF, new File("ok")), null) != null)
			{
				break;
			}
			log.info("Waiting again " + i);
			ThreadUtil.sleep(10);
		}
		assertEquals(FileUtil.listFilesWithExtension(FileUtil.getFileInDirectory(theHF, new File("ok")), null).length, 1);
		assertEquals(myListener.vJMF.size(), 1);
		final JDFJMF elementAt = (JDFJMF) myListener.vJMF.elementAt(0);
		assertEquals(elementAt.getCommand(0).getEnumType(), JDFMessage.EnumType.SubmitQueueEntry);
		assertTrue(elementAt.getCommand(0).getQueueSubmissionParams(0).getURL().endsWith(".jdf"));
	}

	/**
	 * @throws Exception
	 */
	@Test
	public synchronized void testOKFile2() throws Exception
	{
		final MyListener myListener = new MyListener();
		final File file = new File(theHF + File.separator + "f1.jdf");

		doc.write2File(file, 2, false);
		assertTrue(file.exists());

		assertNull(FileUtil.listFilesWithExtension(theStorage, null));
		final QueueHotFolderListenerImpl impl = new QueueHotFolderListenerImpl(myListener, null);
		hf = new QueueHotFolder(theHF, theStorage, null, impl);
		hf.setOKStorage(new File("ok"));
		for (int i = 0; i < 444; i++)
		{
			if (!file.exists())
			{
				break;
			}
			log.info("Waiting " + i);
			ThreadUtil.sleep(100);
		}
		assertFalse(file.exists());
		for (int i = 0; i < 444; i++)
		{
			if (FileUtil.listFilesWithExtension(FileUtil.getFileInDirectory(theHF, new File("ok")), null) == null)
			{
				ThreadUtil.sleep(50);

			}

		}
		assertEquals(FileUtil.listFilesWithExtension(FileUtil.getFileInDirectory(theHF, new File("ok")), null).length, 1);
		assertEquals(myListener.vJMF.size(), 1);
		final JDFJMF elementAt = (JDFJMF) myListener.vJMF.elementAt(0);
		assertEquals(elementAt.getCommand(0).getEnumType(), JDFMessage.EnumType.SubmitQueueEntry);
		assertTrue(elementAt.getCommand(0).getQueueSubmissionParams(0).getURL().endsWith(".jdf"));
	}

	/**
	 * @throws Exception
	 */
	@Test
	public synchronized void teststopStart() throws Exception
	{
		final MyListener myListener = new MyListener();
		final File file = new File(theHF + File.separator + "f1.jdf");
		hf = new QueueHotFolder(theHF, theStorage, null, myListener, null);
		hf.stop();
		doc.write2File(file, 2, false);
		assertTrue(file.exists());
		assertNull(FileUtil.listFilesWithExtension(theStorage, null));
		ThreadUtil.sleep(222);
		assertTrue(file.exists());
		assertNull(FileUtil.listFilesWithExtension(theStorage, null), "File is still there after stop");
		assertEquals(myListener.vJMF.size(), 0);
		hf.restart();
		for (int i = 0; i < 1420; i++)
		{
			if (!file.exists() && !myListener.vJMF.isEmpty())
			{
				break;
			}
			log.info("Waiting " + i);
			ThreadUtil.sleep(10);
		}
		assertFalse(file.exists(), "File is gone after stop");
		assertNull(FileUtil.listFilesWithExtension(theStorage, null));
		assertEquals(myListener.vJMF.size(), 1);
		final JDFJMF elementAt = (JDFJMF) myListener.vJMF.elementAt(0);
		assertEquals(elementAt.getCommand(0).getEnumType(), JDFMessage.EnumType.SubmitQueueEntry);
		assertTrue(elementAt.getCommand(0).getQueueSubmissionParams(0).getURL().endsWith(".jdf"));
	}

	/**
	 *
	 * @see JDFTestCaseBase#tearDown()
	 */
	@Override
	@AfterEach
	public void tearDown() throws Exception
	{
		super.tearDown();
		hf.stop();
		sequential.unlock();
	}

}
