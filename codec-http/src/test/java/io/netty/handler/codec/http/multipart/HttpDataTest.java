/*
 * Copyright 2021 The Netty Project
 *
 * The Netty Project licenses this file to you under the Apache License,
 * version 2.0 (the "License"); you may not use this file except in compliance
 * with the License. You may obtain a copy of the License at:
 *
 *   https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations
 * under the License.
 */
package io.netty.handler.codec.http.multipart;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.PooledByteBufAllocator;
import org.junit.BeforeClass;
import org.junit.Test;

import java.io.IOException;
import java.util.Random;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

public class HttpDataTest {
    private static final byte[] BYTES = new byte[64];

    @BeforeClass
    public static void setUp() {
        Random rndm = new Random();
        rndm.nextBytes(BYTES);
    }

    @Test
    public void testAddContentEmptyBuffer() throws IOException {
        HttpData httpData = new DiskAttribute("test", 10);
        ByteBuf content = PooledByteBufAllocator.DEFAULT.buffer();
        httpData.addContent(content, false);
        assertEquals(0, content.refCnt());
    }

    @Test
    public void testAddContentExceedsMaxSize() {
        HttpData httpData = new DiskAttribute("test", 10);
        httpData.setMaxSize(10);
        doTestAddContentExceedsSize(httpData, "Size exceed allowed maximum capacity");
    }

    @Test
    public void testSetContentExceedsMaxSize() {
        HttpData httpData = new DiskAttribute("test", 10);
        httpData.setMaxSize(10);
        doTestSetContentExceedsSize(httpData, "Size exceed allowed maximum capacity");
    }

    private static void doTestAddContentExceedsSize(HttpData httpData, String expectedMessage) {
        ByteBuf content = PooledByteBufAllocator.DEFAULT.buffer();
        content.writeBytes(BYTES);

        try {
            httpData.addContent(content, false);
            fail("Expected IOException");
        } catch (IOException e) {
            assertEquals(expectedMessage, e.getMessage());
        }

        assertEquals(0, content.refCnt());
    }

    private static void doTestSetContentExceedsSize(HttpData httpData, String expectedMessage) {
        ByteBuf content = PooledByteBufAllocator.DEFAULT.buffer();
        content.writeBytes(BYTES);

        try {
            httpData.setContent(content);
            fail("Expected IOException");
        } catch (IOException e) {
            assertEquals(expectedMessage, e.getMessage());
        }

        assertEquals(0, content.refCnt());
    }
}
