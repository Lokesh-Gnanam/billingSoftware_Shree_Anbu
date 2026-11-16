import React, { useRef, useState, useEffect, useCallback } from 'react';
import { Camera, RefreshCw, Upload, Check, AlertCircle, X, Image as ImageIcon } from 'lucide-react';

interface WebcamCaptureProps {
  onPhotoCaptured: (base64OrDataUrl: string) => void;
  initialPhoto?: string | null;
}

interface CameraError {
  titleTa: string;
  titleEn: string;
  descTa: string;
  descEn: string;
}

export const WebcamCapture: React.FC<WebcamCaptureProps> = ({
  onPhotoCaptured,
  initialPhoto,
}) => {
  const videoRef = useRef<HTMLVideoElement | null>(null);
  const canvasRef = useRef<HTMLCanvasElement | null>(null);
  const activeStreamRef = useRef<MediaStream | null>(null);

  const [isStreaming, setIsStreaming] = useState(false);
  const [isStarting, setIsStarting] = useState(false);
  const [photoPreview, setPhotoPreview] = useState<string | null>(initialPhoto || null);
  const [cameraError, setCameraError] = useState<CameraError | null>(null);

  // Stop all tracks cleanly
  const stopCameraTracks = useCallback(() => {
    if (activeStreamRef.current) {
      activeStreamRef.current.getTracks().forEach((track) => {
        try {
          track.stop();
        } catch (e) {
          // ignore error on stop
        }
      });
      activeStreamRef.current = null;
    }
    if (videoRef.current) {
      videoRef.current.srcObject = null;
    }
    setIsStreaming(false);
    setIsStarting(false);
  }, []);

  // Request camera and attach to mounted video element
  const startCamera = async () => {
    setCameraError(null);
    stopCameraTracks();
    setIsStarting(true);

    // 1. Verify mediaDevices support
    if (
      typeof navigator === 'undefined' ||
      !navigator.mediaDevices ||
      typeof navigator.mediaDevices.getUserMedia !== 'function'
    ) {
      setCameraError({
        titleTa: 'கேமரா இடைமுகம் கிடைக்கவில்லை',
        titleEn: 'MediaDevices API unavailable',
        descTa: 'இந்த சூழலில் கேமரா அணுகல் ஆதரிக்கப்படவில்லை. தயவுசெய்து கோப்பு பதிவேற்றத்தைப் பயன்படுத்தவும்.',
        descEn: 'Webcam API is unavailable in this environment. Please upload a photo file instead.',
      });
      setIsStarting(false);
      return;
    }

    try {
      // 2. Request user media with robust fallback constraints
      let stream: MediaStream;
      try {
        stream = await navigator.mediaDevices.getUserMedia({
          video: {
            width: { ideal: 1280, min: 640 },
            height: { ideal: 720, min: 480 },
            facingMode: 'user',
          },
          audio: false,
        });
      } catch (constraintErr) {
        // Fallback to basic unconstrained video if resolution constraints fail
        stream = await navigator.mediaDevices.getUserMedia({
          video: true,
          audio: false,
        });
      }

      activeStreamRef.current = stream;

      // 3. Attach stream to video element
      if (videoRef.current) {
        const video = videoRef.current;
        video.srcObject = stream;

        // Wait for video playback to start
        await video.play();
        setIsStreaming(true);
      } else {
        // If element is not yet attached, listen via loadedmetadata
        setIsStreaming(true);
      }
    } catch (err: any) {
      stopCameraTracks();
      const errName = err.name || '';
      const errMsg = err.message || '';

      if (errName === 'NotAllowedError' || errName === 'PermissionDeniedError') {
        setCameraError({
          titleTa: 'கேமரா அனுமதி மறுக்கப்பட்டது',
          titleEn: 'Camera Permission Denied',
          descTa: 'Windows தனியுரிமை அமைப்புகள் அல்லது பயன்பாட்டில் கேமரா அனுமதியை சரிபார்க்கவும்.',
          descEn: 'Please allow camera access in Windows Settings > Privacy & Security > Camera.',
        });
      } else if (errName === 'NotFoundError' || errName === 'DevicesNotFoundError') {
        setCameraError({
          titleTa: 'கேமரா கண்டுபிடிக்கப்படவில்லை',
          titleEn: 'No Camera Detected',
          descTa: 'கணினியில் வெப்கேம் இணைக்கப்பட்டுள்ளதா என சரிபார்க்கவும்.',
          descEn: 'No webcam was detected on this system. Please plug in a camera or upload a photo.',
        });
      } else if (errName === 'NotReadableError' || errName === 'TrackStartError') {
        setCameraError({
          titleTa: 'கேமரா பயன்பாட்டில் உள்ளது',
          titleEn: 'Camera In Use',
          descTa: 'வேறொரு செயலி (Skype, Teams, Zoom) கேமராவை பயன்படுத்துகிறதா என சரிபார்க்கவும்.',
          descEn: 'The camera is being used by another application or is locked by Windows.',
        });
      } else {
        setCameraError({
          titleTa: 'கேமரா தொடங்குவதில் பிழை',
          titleEn: 'Camera Error',
          descTa: `பிழை விவரம்: ${errMsg || errName || 'தெரியாத பிழை'}`,
          descEn: `Error: ${errMsg || errName || 'Unknown camera error'}`,
        });
      }
    } finally {
      setIsStarting(false);
    }
  };

  // Capture current frame from video onto canvas
  const takeSnapshot = () => {
    if (!videoRef.current || !canvasRef.current) return;

    const video = videoRef.current;
    const canvas = canvasRef.current;

    const videoWidth = video.videoWidth || 640;
    const videoHeight = video.videoHeight || 480;

    // Crop to 4:5 passport-style portrait if desired, or keep natural aspect
    canvas.width = videoWidth;
    canvas.height = videoHeight;

    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    // Draw frame to canvas
    ctx.drawImage(video, 0, 0, canvas.width, canvas.height);

    // Compress to JPEG with 0.85 quality targeting 300-500 KB
    const dataUrl = canvas.toDataURL('image/jpeg', 0.85);

    setPhotoPreview(dataUrl);
    onPhotoCaptured(dataUrl);

    // Stop camera immediately after capture to release webcam lock
    stopCameraTracks();
  };

  // File Upload fallback
  const handleFileUpload = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;

    // Stop camera if currently open
    stopCameraTracks();

    const reader = new FileReader();
    reader.onload = (event) => {
      const rawDataUrl = event.target?.result as string;
      if (!rawDataUrl) return;

      // Ensure uploaded image is resized/compressed to standard dimensions
      const img = new Image();
      img.onload = () => {
        const canvas = canvasRef.current || document.createElement('canvas');
        let width = img.width;
        let height = img.height;
        const maxDimension = 1200;

        if (width > maxDimension || height > maxDimension) {
          const ratio = Math.min(maxDimension / width, maxDimension / height);
          width = Math.round(width * ratio);
          height = Math.round(height * ratio);
        }

        canvas.width = width;
        canvas.height = height;
        const ctx = canvas.getContext('2d');
        if (ctx) {
          ctx.drawImage(img, 0, 0, width, height);
          const compressed = canvas.toDataURL('image/jpeg', 0.85);
          setPhotoPreview(compressed);
          onPhotoCaptured(compressed);
        } else {
          setPhotoPreview(rawDataUrl);
          onPhotoCaptured(rawDataUrl);
        }
      };
      img.src = rawDataUrl;
    };
    reader.readAsDataURL(file);
  };

  const retakePhoto = () => {
    setPhotoPreview(null);
    onPhotoCaptured('');
    startCamera();
  };

  const clearPhoto = () => {
    stopCameraTracks();
    setPhotoPreview(null);
    onPhotoCaptured('');
  };

  // Clean up on component unmount
  useEffect(() => {
    return () => {
      stopCameraTracks();
    };
  }, [stopCameraTracks]);

  return (
    <div className="bg-brand-surface p-4 rounded-xl border border-brand-border flex flex-col items-center shadow-card">
      <div className="w-full text-xs font-semibold text-brand-text mb-2 flex items-center justify-between">
        <span>வாடிக்கையாளர் புகைப்படம் (Customer Photo)</span>
        <span className="text-[11px] text-brand-primary font-medium">கட்டாயம் (Required)</span>
      </div>

      {/* Main Viewport: Always keep video element in DOM so videoRef is always valid */}
      <div className="w-48 h-56 bg-white rounded-xl overflow-hidden border-2 border-brand-border relative flex items-center justify-center shadow-sm">
        {/* Live Video Preview (hidden when not streaming) */}
        <video
          ref={videoRef}
          className={`w-full h-full object-cover ${isStreaming ? 'block' : 'hidden'}`}
          playsInline
          autoPlay
          muted
        />

        {/* Captured Photo Preview */}
        {photoPreview && !isStreaming && (
          <img
            src={photoPreview}
            alt="Customer Photograph"
            className="w-full h-full object-cover"
          />
        )}

        {/* Empty Placeholder state */}
        {!photoPreview && !isStreaming && (
          <div className="text-center p-4 text-brand-text-secondary flex flex-col items-center">
            <div className="w-12 h-12 rounded-full bg-brand-surface border border-brand-border flex items-center justify-center mb-2 text-brand-primary">
              <Camera className="w-6 h-6" />
            </div>
            <span className="text-xs font-medium text-brand-text">புகைப்படம் இல்லை</span>
            <span className="text-[10px] text-brand-text-secondary mt-0.5">
              (No photo captured)
            </span>
          </div>
        )}

        {/* Loading overlay while camera initializes */}
        {isStarting && (
          <div className="absolute inset-0 bg-white/90 flex flex-col items-center justify-center z-10 text-brand-primary">
            <RefreshCw className="w-6 h-6 animate-spin mb-1" />
            <span className="text-xs font-medium">கேமரா தொடங்குகிறது...</span>
          </div>
        )}

        <canvas ref={canvasRef} className="hidden" />
      </div>

      {/* Camera Error Message */}
      {cameraError && (
        <div className="mt-3 p-2.5 bg-red-50 border border-red-200 rounded-lg text-xs text-red-800 w-full">
          <div className="flex items-center gap-1.5 font-bold text-red-900 mb-0.5">
            <AlertCircle className="w-4 h-4 flex-shrink-0 text-red-600" />
            <span>{cameraError.titleTa}</span>
          </div>
          <div className="text-[11px] text-red-700 leading-tight">
            {cameraError.descTa}
          </div>
          <div className="text-[10px] text-red-600 mt-1 italic">
            {cameraError.descEn}
          </div>
        </div>
      )}

      {/* Control Buttons */}
      <div className="mt-3 flex flex-wrap gap-2 justify-center w-full">
        {photoPreview && !isStreaming ? (
          <>
            <button
              type="button"
              onClick={retakePhoto}
              className="flex-1 flex items-center justify-center gap-1 px-3 py-1.5 bg-white hover:bg-brand-surface text-brand-text text-xs font-semibold rounded-lg border border-brand-border transition shadow-sm"
            >
              <RefreshCw className="w-3.5 h-3.5 text-brand-primary" />
              <span>மீண்டும் எடு (Retake)</span>
            </button>
            <button
              type="button"
              onClick={clearPhoto}
              className="px-2.5 py-1.5 bg-white hover:bg-red-50 text-red-600 text-xs font-semibold rounded-lg border border-red-200 transition"
              title="புகைப்படத்தை நீக்கு"
            >
              <X className="w-3.5 h-3.5" />
            </button>
          </>
        ) : isStreaming ? (
          <>
            <button
              type="button"
              onClick={takeSnapshot}
              className="flex-1 flex items-center justify-center gap-1 px-4 py-2 bg-brand-primary hover:bg-brand-primary-hover text-white text-xs font-bold rounded-lg shadow-md transition"
            >
              <Check className="w-4 h-4" />
              <span>படம் பிடி (Capture)</span>
            </button>
            <button
              type="button"
              onClick={stopCameraTracks}
              className="px-3 py-2 bg-white hover:bg-slate-100 text-brand-text text-xs font-medium rounded-lg border border-brand-border transition"
            >
              <X className="w-4 h-4" />
            </button>
          </>
        ) : (
          <button
            type="button"
            onClick={startCamera}
            disabled={isStarting}
            className="flex-1 flex items-center justify-center gap-1.5 px-3 py-2 bg-brand-primary hover:bg-brand-primary-hover text-white text-xs font-bold rounded-lg shadow-sm transition disabled:opacity-50"
          >
            <Camera className="w-4 h-4 text-brand-accent" />
            <span>கேமரா திற (Open Camera)</span>
          </button>
        )}

        <label className="flex items-center justify-center gap-1 px-3 py-2 bg-white hover:bg-brand-surface text-brand-text text-xs font-semibold rounded-lg border border-brand-border cursor-pointer transition shadow-sm">
          <Upload className="w-3.5 h-3.5 text-brand-primary" />
          <span>கோப்பு (Upload)</span>
          <input
            type="file"
            accept="image/*"
            onChange={handleFileUpload}
            className="hidden"
          />
        </label>
      </div>
    </div>
  );
};
