import { defineStore } from "pinia";
import { ref, computed } from "vue";
import { analyzeImage } from "@/api/vision";

export const useVisionStore = defineStore("vision", () => {
  const selectedFile = ref(null);
  const previewUrl = ref("");
  const loading = ref(false);
  const error = ref("");
  const result = ref(null);

  const hasFile = computed(() => !!selectedFile.value);

  const setFile = (file) => {
    selectedFile.value = file || null;
    error.value = "";
    result.value = null;

    if (previewUrl.value) {
      URL.revokeObjectURL(previewUrl.value);
      previewUrl.value = "";
    }

    if (file) {
      previewUrl.value = URL.createObjectURL(file);
    }
  };

  const clear = () => {
    selectedFile.value = null;
    error.value = "";
    result.value = null;
    if (previewUrl.value) {
      URL.revokeObjectURL(previewUrl.value);
      previewUrl.value = "";
    }
  };

  const analyze = async () => {
    if (!selectedFile.value || loading.value) {
      return null;
    }

    loading.value = true;
    error.value = "";

    try {
      const data = await analyzeImage(selectedFile.value);
      result.value = data;
      return data;
    } catch (err) {
      error.value = err.message || "识别失败";
      result.value = null;
      throw err;
    } finally {
      loading.value = false;
    }
  };

  return {
    selectedFile,
    previewUrl,
    loading,
    error,
    result,
    hasFile,
    setFile,
    clear,
    analyze,
  };
});
