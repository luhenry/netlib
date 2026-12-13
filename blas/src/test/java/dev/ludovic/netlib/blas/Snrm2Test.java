/*
 * Copyright 2020, 2021, Ludovic Henry
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 *
 * Please contact git@ludovic.dev or visit ludovic.dev if you need additional
 * information or have any questions.
 */

package dev.ludovic.netlib.blas;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;

import static dev.ludovic.netlib.test.TestHelpers.*;

public class Snrm2Test extends BLASTest {

    @ParameterizedTest
    @MethodSource("BLASImplementations")
    void testSanity(BLAS blas) {
        assertEquals(f2j.snrm2(M / 1, sX, 1), blas.snrm2(M / 1, sX, 1), sepsilon);
        assertEquals(f2j.snrm2(M / 2, sX, 2), blas.snrm2(M / 2, sX, 2), sepsilon);
    }

    @ParameterizedTest
    @MethodSource("BLASImplementations")
    void testNonUnitStride(BLAS blas) {
        int n = M / 3;
        assertEquals(f2j.snrm2(n, sX, 3), blas.snrm2(n, sX, 3), sepsilon);
    }

    @ParameterizedTest
    @MethodSource("BLASImplementations")
    void testZeroN(BLAS blas) {
        assertEquals(0.0f, blas.snrm2(0, sX, 1));
    }

    @ParameterizedTest
    @MethodSource("BLASImplementations")
    void testSingleElement(BLAS blas) {
        assertEquals(f2j.snrm2(1, sX, 1), blas.snrm2(1, sX, 1), sepsilon);
    }

    @ParameterizedTest
    @MethodSource("BLASImplementations")
    void testAllSizes(BLAS blas) {
        // Covers every split between the unrolled, single-vector and scalar loops.
        for (int n = 0; n <= sXlong.length; n++) {
            float expected = f2j.snrm2(n, sXlong, 1);
            // Float sums of a few hundred terms differ from the reference by a few
            // ulps whatever the summation order, so scale the tolerance.
            assertEquals(expected, blas.snrm2(n, sXlong, 1), Math.max(sepsilon, 1e-6f * Math.abs(expected)), "n = " + n);
        }
    }

    @ParameterizedTest
    @MethodSource("BLASImplementations")
    void testOutOfBound(BLAS blas) {
        assertThrows(java.lang.IndexOutOfBoundsException.class, () -> {
            blas.snrm2(M + 1, sX, 1);
        });
    }

    @ParameterizedTest
    @MethodSource("BLASImplementations")
    void testNullArray(BLAS blas) {
        assertThrows(java.lang.NullPointerException.class, () -> {
            blas.snrm2(M, null, 1);
        });
    }
}
