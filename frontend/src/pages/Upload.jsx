import React, { useRef, useState } from 'react';
import toast from 'react-hot-toast';
import { MdUploadFile } from 'react-icons/md';
import { Button, Card } from '../components/UI';
import { statementsApi } from '../api/statements';
import '../styles/pages.css';

const Upload = () => {
  const fileRef = useRef(null);
  const [file, setFile] = useState(null);
  const [loading, setLoading] = useState(false);

  const pick = () => fileRef.current?.click();

  const onChange = (e) => {
    const f = e.target.files?.[0];
    setFile(f || null);
  };

  const onUpload = async () => {
    if (!file) return toast.error('Please select a file');
    setLoading(true);
    try {
      const res = await statementsApi.upload(file);
      toast.success(res?.data || 'Statement processed successfully');
      setFile(null);
      if (fileRef.current) fileRef.current.value = '';
    } catch (err) {
      toast.error(err?.response?.data || 'Upload failed');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="upload-page">
      <div>
      <h1 className="page-title">Upload</h1>
      </div>
      <Card title="Bank statement upload">
        <div className="upload-zone" role="button" tabIndex={0} onClick={pick} onKeyDown={(e) => e.key === 'Enter' && pick()}>
          <div className="icon"><MdUploadFile /></div>
          <div><strong>{file ? file.name : 'Click to select a file'}</strong></div>
          <div className="hint">Supported: PDF/CSV (as configured in backend)</div>
          <input ref={fileRef} type="file" onChange={onChange} />
        </div>

        <div className="form-actions">
          <Button onClick={onUpload} loading={loading}>Upload & Process</Button>
        </div>
      </Card>
    </div>
  );
};

export default Upload;

