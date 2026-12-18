
import { useRef, useState } from "react";
import { useNavigate } from "react-router-dom";
import { Mic, Square, Upload, ArrowRight, RotateCcw } from "lucide-react";

export default function Record() {
  const [recording, setRecording] = useState(false);
  const [audioUrl, setAudioUrl] = useState("");
  const [file, setFile] = useState(null);
  const [seconds, setSeconds] = useState(0);

  const mediaRecorder = useRef(null);
  const chunks = useRef([]);
  const timer = useRef(null);
  const navigate = useNavigate();

  async function startRecording() {
    try {
      const stream = await navigator.mediaDevices.getUserMedia({ audio: true });
      chunks.current = [];

      const recorder = new MediaRecorder(stream);
      mediaRecorder.current = recorder;

      recorder.ondataavailable = (event) => {
        if (event.data.size > 0) chunks.current.push(event.data);
      };

      recorder.onstop = () => {
        const blob = new Blob(chunks.current, { type: recorder.mimeType });
        const recordedFile = new File([blob], "recipe-recording.webm", {
          type: blob.type,
        });

        setFile(recordedFile);
        setAudioUrl(URL.createObjectURL(blob));
        stream.getTracks().forEach((track) => track.stop());
      };

      recorder.start();
      setRecording(true);
      setSeconds(0);

      timer.current = setInterval(() => {
        setSeconds((value) => value + 1);
      }, 1000);
    } catch {
      alert("Please allow microphone access to record your recipe.");
    }
  }

  function stopRecording() {
    if (mediaRecorder.current?.state === "recording") {
      mediaRecorder.current.stop();
    }
    clearInterval(timer.current);
    setRecording(false);
  }

  function handleUpload(event) {
    const selectedFile = event.target.files[0];
    if (!selectedFile) return;

    setFile(selectedFile);
    setAudioUrl(URL.createObjectURL(selectedFile));
  }

  function resetRecording() {
    setFile(null);
    setAudioUrl("");
    setSeconds(0);
  }

  function continueToTranscript() {
    if (!file) return;

    // Temporary browser storage for the next page.
    // We'll replace this with backend upload integration.
    const data = {
      name: file.name,
      type: file.type,
      url: audioUrl,
    };

    sessionStorage.setItem("recipeAudio", JSON.stringify(data));
    navigate("/transcript");
  }

  const formatTime = (time) =>
    `${String(Math.floor(time / 60)).padStart(2, "0")}:${String(time % 60).padStart(2, "0")}`;

  return (
    <main className="record-page">
      <div className="record-heading">
        <span className="eyebrow">YOUR FAMILY'S STORY STARTS HERE</span>
        <h1>Let's preserve a little <span>magic.</span></h1>
        <p>Ask your loved one to explain their recipe just as they always do.</p>
      </div>

      <div className="record-card">
        <div className={`mic-circle ${recording ? "recording" : ""}`}>
          <Mic size={42} />
        </div>

        <h2>{recording ? "Listening to your story..." : "Ready to record?"}</h2>
        <p className="record-description">
          {recording
            ? "Let them speak naturally. No need to rush."
            : "Find a quiet spot and let the cooking memories flow."}
        </p>

        <div className="record-timer">{formatTime(seconds)}</div>

        {!recording && !file && (
          <button className="record-button" onClick={startRecording}>
            <Mic size={19} /> Start Recording
          </button>
        )}

        {recording && (
          <button className="record-button stop-button" onClick={stopRecording}>
            <Square size={17} /> Stop Recording
          </button>
        )}

        {file && !recording && (
          <div className="audio-preview">
            <p><strong>Audio ready:</strong> {file.name}</p>
            <audio controls src={audioUrl} />
            <button className="reset-button" onClick={resetRecording}>
              <RotateCcw size={16} /> Record again / Choose another
            </button>
          </div>
        )}

        {!recording && (
          <label className="upload-button">
            <Upload size={18} /> Upload an audio file instead
            <input
              type="file"
              accept="audio/*"
              onChange={handleUpload}
              hidden
            />
          </label>
        )}

        {file && !recording && (
          <button className="continue-button" onClick={continueToTranscript}>
            Continue <ArrowRight size={18} />
          </button>
        )}

        <p className="privacy-note">Your family's stories deserve to be kept safe.</p>
      </div>
    </main>
  );
}
