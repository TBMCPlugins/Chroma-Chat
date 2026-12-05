package buttondevteam.chat

import org.junit.runner.Runner
import org.junit.runner.notification.RunNotifier
import org.junit.runners.BlockJUnit4ClassRunner
import org.junit.runners.Suite
import org.junit.runners.model.FrameworkMethod
import org.junit.runners.model.Statement
import org.junit.runners.model.TestClass
import java.lang.reflect.Modifier

/**
 * Based on [org.junit.runners.Parameterized]
 *
 * @author NorbiPeti
 */
class ObjectTestRunner(klass: Class<*>) : Suite(klass, mutableListOf()) {
    /**
     * Annotation for a method which provides parameters to be injected into the test class constructor by `Parameterized`
     */
    @Retention(AnnotationRetention.RUNTIME)
    @Target(AnnotationTarget.FUNCTION, AnnotationTarget.PROPERTY_GETTER, AnnotationTarget.PROPERTY_SETTER)
    annotation class Objects

    private class TestClassRunnerForObjects(
        type: Class<*>?,
        private val objectList: MutableList<Any?>,
        private val fParameterSetNumber: Int
    ) : BlockJUnit4ClassRunner(type) {
        @Throws(Exception::class)
        public override fun createTest(): Any? {
            return objectList[fParameterSetNumber]
        }

        protected override fun getName(): String = String.format("[%s]", fParameterSetNumber)

        protected override fun testName(method: FrameworkMethod): String {
            return java.lang.String.format("%s[%s]", method.name, fParameterSetNumber)
        }

        protected override fun validateConstructor(errors: MutableList<Throwable?>?) {
            validateOnlyOneConstructor(errors)
        }

        protected override fun classBlock(notifier: RunNotifier?): Statement? {
            return childrenInvoker(notifier)
        }

        protected override fun getRunnerAnnotations(): Array<out Annotation> = emptyArray<Annotation>()
    }

    private val runners = mutableListOf<Runner>()

    /**
     * Only called reflectively. Do not use programmatically.
     */
    init {
        val objectsList = getObjectsList(testClass)
        for (i in objectsList.indices) runners.add(
            TestClassRunnerForObjects(
                testClass.javaClass,
                objectsList,
                i
            )
        )
    }

    protected override fun getChildren(): List<Runner> = runners

    @Throws(Throwable::class)
    private fun getObjectsList(klass: TestClass): MutableList<Any?> {
        @Suppress("UNCHECKED_CAST")
        return getObjectsMethod(klass).invokeExplosively(null) as MutableList<Any?>
    }

    companion object {
        @Throws(Exception::class)
        fun getObjectsMethod(testClass: TestClass): FrameworkMethod {
            val methods: MutableList<FrameworkMethod> = testClass.getAnnotatedMethods(Objects::class.java)
            for (each in methods) {
                val modifiers: Int = each.method.modifiers
                if (Modifier.isStatic(modifiers) && Modifier.isPublic(modifiers)) return each
            }

            throw Exception("No public static parameters method on class " + testClass.getName())
        }
    }
}
