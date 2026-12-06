Source for diagnostic probes and experimental active overlay.
WeaveActive.java: exact OEM call-site instrumentation with input SHA-256 guards.
active/: active state machine, OEM adapter, DSI category sender and hook.
ActiveClassProbe.java: isolated real-overlay class lookup without OEM initialization.
ActiveSelfTest.java: isolated mock-host checks; does not drive vehicle services.
LegacyClassfile.java: narrow reviewed-source classfile converter, not a general backporter.
router/: earlier isolated routing core/test; not the active OEM adapter.
test-combined.py: simulated SD script tests, Linux only.
Build requires the original firmware classes and Foundation/DSI interfaces, ASM and JDK.
No redistributed full firmware or original launcher script is included.
