package com.example.lab1.data.ml

import android.content.Context
import com.example.lab1.core.logging.AppLog
import com.example.lab1.domain.config.AiConfig
import com.example.lab1.domain.device.AccessClassifier
import com.example.lab1.domain.model.AccessClass
import com.example.lab1.domain.model.Prediction
import dagger.hilt.android.qualifiers.ApplicationContext
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.io.IOException
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel
import javax.inject.Inject

private const val TAG = "SafeBox/TfLiteClassifier"
private const val MODEL_FILE = "safe_access_model.tflite"
private const val LABELS_FILE = "labels.txt"

/**
 * ML wrapper: loads the TensorFlow Lite model from assets into memory and runs inference
 * on the device, without calling the cloud. A model failure must not crash the app: the classifier
 * reports isAvailable = false and the threshold logic of Lab 4 works without it.
 * Not a singleton: every owner gets its own interpreter and closes it.
 */
class TfLiteAccessClassifier @Inject constructor(
    @ApplicationContext context: Context
) : AccessClassifier {

    private val interpreter: Interpreter?
    private val labels: List<AccessClass>

    init {
        var loadedInterpreter: Interpreter? = null
        var loadedLabels: List<AccessClass> = emptyList()
        try {
            loadedLabels = context.assets.open(LABELS_FILE).bufferedReader()
                .useLines { lines -> lines.filter(String::isNotBlank).map(AccessClass::valueOf).toList() }
            loadedInterpreter = Interpreter(loadModelFile(context))
        } catch (e: IOException) {
            AppLog.e(TAG, "Model file not found", e)
        } catch (e: RuntimeException) {
            AppLog.e(TAG, "Failed to initialize TensorFlow Lite", e)
        }
        interpreter = loadedInterpreter
        labels = loadedLabels
    }

    override val isAvailable: Boolean get() = interpreter != null

    override fun classify(window: FloatArray): Prediction {
        val model = checkNotNull(interpreter) { "The model is not loaded" }
        require(window.size == AiConfig.WINDOW) {
            "Expected a window of ${AiConfig.WINDOW} values, got ${window.size}"
        }
        val input = arrayOf(window)                         // float32 tensor [1, 20]
        val output = arrayOf(FloatArray(labels.size))       // float32 tensor [1, 4]
        model.run(input, output)
        val probabilities = output[0]
        val best = probabilities.indices.maxBy { probabilities[it] }
        return Prediction(labels[best], probabilities[best], probabilities.toList())
    }

    override fun close() {
        interpreter?.close()
    }

    /** Maps the model file into memory (memory-mapped) without copying it to the Java heap. */
    private fun loadModelFile(context: Context): MappedByteBuffer =
        context.assets.openFd(MODEL_FILE).use { descriptor ->
            FileInputStream(descriptor.fileDescriptor).channel.use { channel ->
                channel.map(FileChannel.MapMode.READ_ONLY, descriptor.startOffset, descriptor.declaredLength)
            }
        }
}
