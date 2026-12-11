import api from "@/api/axios";
export async function saveProfilePhoto(employeeId: string, file: File | null) {
  if (!file) return;
  const content = await new Promise<string>((resolve, reject) => {
    const reader = new FileReader();
    reader.onload = () => resolve(String(reader.result).split(",")[1] ?? "");
    reader.onerror = reject;
    reader.readAsDataURL(file);
  });
  await api.put(`/portal/employees/${employeeId}/photo`, {
    contentType: file.type,
    data: content,
  });
}
