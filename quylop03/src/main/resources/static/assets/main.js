const input = document.querySelector('[name=proof]');
input?.addEventListener('change', () => {
  const img = document.getElementById('preview');
  if (img.src) URL.revokeObjectURL(img.src);
  const file = input.files[0];
  img.hidden = !file;
  if (file) img.src = URL.createObjectURL(file);
  input.setCustomValidity(file && file.size > 5242880 ? 'Ảnh vượt quá 5 MB.' : '');
});
for (const form of document.querySelectorAll('.delete')) {
  form.addEventListener('submit', event => {
    const code = form.querySelector('button').dataset.code;
    if (!confirm('Xóa vĩnh viễn bản ghi ' + code + '?')) event.preventDefault();
  });
}
const review = document.querySelector('.review');
review?.addEventListener('submit', e => {
  const reason = review.elements.reason;
  if (e.submitter.value === 'REJECTED' && !reason.value.trim()) {
    e.preventDefault();
    reason.setCustomValidity('Nhập lý do từ chối.');
    reason.reportValidity();
    reason.setCustomValidity('');
  }
});
