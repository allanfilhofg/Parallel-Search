
import org.jocl.*;
import static org.jocl.CL.*;
import java.util.HashMap;
import java.util.Map;

public class ParallelGPU {

    // Codigo executado na GPU usando OpenCL
    private static final String kernelSource =
        "__kernel void countOccurrences(" +
        "    __global const int *wordIds, " +
        "    const int wordCount, " +
        "    const int targetId, " +
        "    __global int *result) {" +

        "    int gid = get_global_id(0);" +

        "    if (gid < wordCount && wordIds[gid] == targetId) {" +
        "        atomic_inc((volatile __global int *)result);" +
        "    }" +
        "}";

    public static long count(String[] words, String target)
            throws Exception {

        if (words.length == 0) {
            return 0;
        }

        // 1. Codifica as palavras em identificadores unicos
        Map<String, Integer> dictionary = new HashMap<>();

        int[] wordIds = new int[words.length];

        int nextId = 1;

        for (int i = 0; i < words.length; i++) {

            Integer id = dictionary.get(words[i]);

            if (id == null) {
                id = nextId++;
                dictionary.put(words[i], id);
            }

            wordIds[i] = id;
        }

        Integer targetId = dictionary.get(target);

        if (targetId == null) {
            return 0;
        }

        // 2. Inicializa o OpenCL
        CL.setExceptionsEnabled(true);

        int[] numPlatforms = new int[1];

        clGetPlatformIDs(0, null, numPlatforms);

        if (numPlatforms[0] == 0) {
            throw new RuntimeException(
                "Nenhuma plataforma OpenCL encontrada."
            );
        }

        cl_platform_id[] platforms =
            new cl_platform_id[numPlatforms[0]];

        clGetPlatformIDs(
            platforms.length,
            platforms,
            null
        );

        cl_device_id device = null;

        // Procura uma GPU disponivel
        for (cl_platform_id platform : platforms) {

            int[] numDevices = new int[1];

            int status = clGetDeviceIDs(
                platform,
                CL_DEVICE_TYPE_GPU,
                0,
                null,
                numDevices
            );

            if (status == CL_DEVICE_NOT_FOUND ||
                numDevices[0] == 0) {
                continue;
            }

            cl_device_id[] devices =
                new cl_device_id[numDevices[0]];

            clGetDeviceIDs(
                platform,
                CL_DEVICE_TYPE_GPU,
                devices.length,
                devices,
                null
            );

            device = devices[0];
            break;
        }

        if (device == null) {
            throw new RuntimeException(
                "Nenhuma GPU compativel com OpenCL foi encontrada."
            );
        }

        // 3. Cria o contexto e a fila de comandos
        cl_context context = clCreateContext(
            null,
            1,
            new cl_device_id[]{device},
            null,
            null,
            null
        );

        cl_command_queue queue = clCreateCommandQueue(
            context,
            device,
            0,
            null
        );

        cl_program program = null;
        cl_kernel kernel = null;
        cl_mem wordsBuffer = null;
        cl_mem resultBuffer = null;

        try {

            // 4. Compila o codigo OpenCL
            program = clCreateProgramWithSource(
                context,
                1,
                new String[]{kernelSource},
                null,
                null
            );

            clBuildProgram(
                program,
                0,
                null,
                null,
                null,
                null
            );

            kernel = clCreateKernel(
                program,
                "countOccurrences",
                null
            );

            // 5. Envia os dados para a GPU
            wordsBuffer = clCreateBuffer(
                context,
                CL_MEM_READ_ONLY | CL_MEM_COPY_HOST_PTR,
                (long) Sizeof.cl_int * wordIds.length,
                Pointer.to(wordIds),
                null
            );

            int[] result = {0};

            resultBuffer = clCreateBuffer(
                context,
                CL_MEM_READ_WRITE | CL_MEM_COPY_HOST_PTR,
                Sizeof.cl_int,
                Pointer.to(result),
                null
            );

            // 6. Configura os argumentos do kernel
            clSetKernelArg(
                kernel, 0,
                Sizeof.cl_mem,
                Pointer.to(wordsBuffer)
            );

            clSetKernelArg(
                kernel, 1,
                Sizeof.cl_int,
                Pointer.to(new int[]{words.length})
            );

            clSetKernelArg(
                kernel, 2,
                Sizeof.cl_int,
                Pointer.to(new int[]{targetId})
            );

            clSetKernelArg(
                kernel, 3,
                Sizeof.cl_mem,
                Pointer.to(resultBuffer)
            );

            // 7. Executa o kernel na GPU
            long[] globalWorkSize = {words.length};

            clEnqueueNDRangeKernel(
                queue,
                kernel,
                1,
                null,
                globalWorkSize,
                null,
                0,
                null,
                null
            );

            clFinish(queue);

            // 8. Recupera o resultado
            clEnqueueReadBuffer(
                queue,
                resultBuffer,
                CL_TRUE,
                0,
                Sizeof.cl_int,
                Pointer.to(result),
                0,
                null,
                null
            );

            return result[0];

        } finally {

            // 9. Libera os recursos do OpenCL
            if (resultBuffer != null) {
                clReleaseMemObject(resultBuffer);
            }

            if (wordsBuffer != null) {
                clReleaseMemObject(wordsBuffer);
            }

            if (kernel != null) {
                clReleaseKernel(kernel);
            }

            if (program != null) {
                clReleaseProgram(program);
            }

            clReleaseCommandQueue(queue);
            clReleaseContext(context);
        }
    }
}
