import { useId, useState } from 'react';
import { useForm } from 'react-hook-form';
import Modal from './Modal';

/** A modal holding a react-hook-form form; backend field errors are shown next to their inputs. */
export default function ModalForm({ title, defaultValues, onSubmit, onClose, submitLabel = 'Save', children }) {
  const formId = useId();
  const [serverError, setServerError] = useState('');
  const form = useForm({ defaultValues });
  const { errors, isSubmitting } = form.formState;

  const submit = async (values) => {
    setServerError('');
    try {
      await onSubmit(values);
    } catch (error) {
      Object.entries(error.validationErrors || {}).forEach(([field, message]) => form.setError(field, { message }));
      setServerError(error.message);
    }
  };

  return (
    <Modal title={title} onClose={onClose} size="modal-lg" footer={(
      <>
        <button type="button" className="btn btn-outline-primary" onClick={onClose}>Cancel</button>
        <button type="submit" form={formId} className="btn btn-primary" disabled={isSubmitting}>
          {isSubmitting ? 'Saving…' : submitLabel}
        </button>
      </>
    )}>
      <form id={formId} noValidate onSubmit={form.handleSubmit(submit)}>
        {serverError && <div className="alert alert-danger" role="alert">{serverError}</div>}
        <div className="row g-3">{children({ register: form.register, errors })}</div>
      </form>
    </Modal>
  );
}
