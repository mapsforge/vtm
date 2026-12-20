package org.oscim.renderer;

import org.oscim.renderer.NativeBufferPool.BufferItem;
import org.oscim.utils.pool.Inlist;
import org.oscim.utils.pool.Pool;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.nio.ShortBuffer;

/**
 * Pool to retrieve temporary native buffer on GL-Thread:
 * This pool ensures to not use the same buffer to upload data twice
 * within a frame.
 * - Contrary to what the OpenGL doc says data seems *not* to be
 * always* copied after glBufferData returns...
 * - Somehow it does always copy when using Android GL bindings
 * but not when using libgdx bindings (LWJGL or AndroidGL20)
 * <p/>
 * By default the pool never shrinks: it keeps as many buffers as were needed
 * within a single frame, each grown to the largest size it ever served.
 * Use {@link #setMaxPooledBytes(int)} to bound the memory retained between
 * frames and {@link #requestTrim()} to release all unused buffers.
 * <p/>
 * Note: on Android {@link ByteBuffer#allocateDirect(int)} is backed by memory
 * counted against the Java heap limit, so a large peak-hold pool can
 * contribute to OutOfMemoryErrors. Bounding the pool trades that memory for
 * more allocation churn when large uploads occur.
 */
public class NativeBufferPool extends Pool<BufferItem> {

    static final class BufferItem extends Inlist<BufferItem> {
        ByteBuffer byteBuffer;
        ShortBuffer sBuffer;
        FloatBuffer fBuffer;
        IntBuffer iBuffer;

        int size;

        void growBuffer(int size) {
            //log.debug("grow buffer " + size);
            // 32kb min size
            if (size < (1 << 15))
                size = (1 << 15);

            byteBuffer = ByteBuffer
                    .allocateDirect(size)
                    .order(ByteOrder.nativeOrder());
            this.size = size;

            sBuffer = null;
            iBuffer = null;
            fBuffer = null;
        }
    }

    /**
     * Maximum number of bytes retained by pooled (unused) buffers after a
     * frame. {@link Integer#MAX_VALUE} (default) means unlimited.
     */
    private static volatile int sMaxPooledBytes = Integer.MAX_VALUE;

    private static volatile boolean sTrimRequested;

    /**
     * Limit the total capacity of buffers kept in the pool between frames.
     * Buffers in use during a frame are never affected; when released at the
     * end of a frame, the smallest buffers are kept while their summed
     * capacity stays within the limit and the rest are dropped so that their
     * memory can be garbage collected. Frames that need more memory than the
     * limit still work, but the buffers are reallocated more often.
     * <p/>
     * Default is unlimited (previous behaviour). May be called from any thread;
     * takes effect at the end of the next frame.
     *
     * @param bytes maximum retained bytes, values &lt;= 0 retain nothing,
     *              {@link Integer#MAX_VALUE} disables the limit.
     */
    public static void setMaxPooledBytes(int bytes) {
        sMaxPooledBytes = Math.max(bytes, 0);
    }

    public static int getMaxPooledBytes() {
        return sMaxPooledBytes;
    }

    /**
     * Request that all unused pooled buffers are released at the end of the
     * next frame. May be called from any thread (the actual release happens
     * on the GL thread in {@link #releaseBuffers()}).
     */
    public static void requestTrim() {
        sTrimRequested = true;
    }

    private BufferItem mUsedBuffers;

    @Override
    protected BufferItem createItem() {
        // unused;
        return null;
    }

    public BufferItem get(int size) {
        BufferItem b = mPool;

        if (b == null) {
            b = new BufferItem();
        } else {
            mPool = b.next;
            b.next = null;
        }
        if (b.size < size)
            b.growBuffer(size);

        mUsedBuffers = Inlist.push(mUsedBuffers, b);

        return b;
    }

    public void releaseBuffers() {
        mUsedBuffers = releaseAll(mUsedBuffers);

        /* one-shot trim: release all unused buffers */
        if (sTrimRequested) {
            sTrimRequested = false;
            enforceLimit(0);
            return;
        }

        /* retention cap, disabled by default */
        int max = sMaxPooledBytes;
        if (max == Integer.MAX_VALUE)
            return;
        enforceLimit(max);
    }

    /**
     * Drops pooled (unused) buffers exceeding 'max' total bytes, preferring
     * to keep the smaller ones. Only call on GL thread after all used buffers
     * have been released.
     */
    void enforceLimit(int max) {
        // sort pooled items by ascending size
        BufferItem sorted = null;
        BufferItem item = mPool;
        mPool = null;
        while (item != null) {
            BufferItem next = item.next;
            item.next = null;
            if (sorted == null || item.size < sorted.size) {
                item.next = sorted;
                sorted = item;
            } else {
                BufferItem p = sorted;
                while (p.next != null && p.next.size <= item.size)
                    p = p.next;
                item.next = p.next;
                p.next = item;
            }
            item = next;
        }

        // keep smallest items while within budget, drop the rest
        long sum = 0;
        while (sorted != null) {
            BufferItem next = sorted.next;
            sorted.next = null;
            sum += sorted.size;
            if (sum <= max) {
                sorted.next = mPool;
                mPool = sorted;
            } else {
                sorted.byteBuffer = null;
                sorted.sBuffer = null;
                sorted.fBuffer = null;
                sorted.iBuffer = null;
                sorted.size = 0;
            }
            sorted = next;
        }
    }

    /**
     * Only use on GL Thread! Get a native ShortBuffer for temporary use.
     */
    public ShortBuffer getShortBuffer(int size) {
        BufferItem b = get(size * 2);

        if (b.sBuffer == null) {
            b.byteBuffer.clear();
            b.sBuffer = b.byteBuffer.asShortBuffer();
        } else {
            b.sBuffer.clear();
        }
        return b.sBuffer;
    }

    /**
     * Only use on GL Thread! Get a native FloatBuffer for temporary use.
     */
    public FloatBuffer getFloatBuffer(int size) {
        BufferItem b = get(size * 4);
        if (b.fBuffer == null) {
            b.byteBuffer.clear();
            b.fBuffer = b.byteBuffer.asFloatBuffer();
        } else {
            b.fBuffer.clear();
        }
        b.fBuffer.clear();

        return b.fBuffer;
    }

    /**
     * Only use on GL Thread! Get a native IntBuffer for temporary use.
     */
    public IntBuffer getIntBuffer(int size) {
        BufferItem b = get(size * 4);
        if (b.iBuffer == null) {
            b.byteBuffer.clear();
            b.iBuffer = b.byteBuffer.asIntBuffer();
        } else {
            b.iBuffer.clear();
        }
        return b.iBuffer;
    }

}
