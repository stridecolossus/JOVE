package org.sarge.jove.platform.vulkan.render;

class FrameComposerTest {
//	private static class ComposedFramebuffer extends MockFramebuffer {
//		boolean begin;
//		boolean end;
//
//		@Override
//		public Command begin(VkSubpassContents contents) {
//			begin = true;
//			assertEquals(VkSubpassContents.INLINE, contents);
//			return super.begin(contents);
//		}
//
//		@Override
//		public Command end() {
//			end = true;
//			return super.end();
//		}
//	}
//
//	private FrameComposer composer;
//	private Command.Pool pool;
//	private ComposedFramebuffer framebuffer;
//
//	@BeforeEach
//	void before() {
//		final var sequence = new RenderSequence() {
//			@Override
//			public void build(int index, Buffer buffer) {
//				assertEquals(1, index);
//				assertNotNull(buffer);
//			}
//		};
//
//		final var device = new MockLogicalDevice(new MockCommandLibrary());
//		pool = Command.Pool.create(device, device.queue());
//
//		framebuffer = new ComposedFramebuffer();
//		composer = new FrameComposer(pool, sequence);
//	}
//
//	@Test
//	void compose() {
//		final Buffer buffer = composer.compose(1, framebuffer);
//		assertEquals(true, buffer.isReady());
//		assertEquals(true, buffer.isPrimary());
//		assertEquals(pool, buffer.pool());
////		// TODO - how to check buffer was created with correct flags? => would need to check vkBeginCommandBuffer()
////		assertEquals(buffer, sequence.get());
//		assertEquals(true, framebuffer.begin);
//		assertEquals(true, framebuffer.end);
//	}
}
