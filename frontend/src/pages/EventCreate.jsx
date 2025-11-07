

// src/pages/EventCreate.jsx
import { useState } from "react";
import { useNavigate } from "react-router-dom";
import axios from "../api/axiosInstance";
import "../index.css";

export default function EventCreate() {
  const navigate = useNavigate();
  const [formData, setFormData] = useState({
    title: "",
    startTime: "",
    endTime: "",
    status: "",
  });

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData({ ...formData, [name]: value });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      const ownerId = localStorage.getItem("userId");
      await axios.post("/events", {
        ...formData,
        ownerId,
        startTime: new Date(formData.startTime).toISOString(),
        endTime: new Date(formData.endTime).toISOString(),
      });
      alert("Event created!");
      navigate("/");
    } catch (err) {
      console.error(err);
      alert("Failed to create event.");
    }
  };

  return (
    <div className="event-container">
      <h2 className="event-heading">Create Event</h2>
      <form className="event-form" onSubmit={handleSubmit}>
        <label>Title:</label>
        <input type="text" name="title" value={formData.title} onChange={handleChange} required />

        <label>Start Time:</label>
        <input type="datetime-local" name="startTime" value={formData.startTime} onChange={handleChange} required />

        <label>End Time:</label>
        <input type="datetime-local" name="endTime" value={formData.endTime} onChange={handleChange} required />

        <label>Status:</label>
        <select name="status" value={formData.status} onChange={handleChange} required>
          <option value="">Select status</option>
          <option value="ACTIVE">BUSY</option>
          <option value="PENDING">SWAPPABLE</option>
          <option value="COMPLETED">SWAP_PENDING</option>
        </select>

        <button type="submit">Create Event</button>
      </form>
    </div>
  );
}
