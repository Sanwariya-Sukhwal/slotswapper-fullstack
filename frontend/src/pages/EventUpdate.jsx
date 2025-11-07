// src/pages/EventUpdate.jsx
import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import axios from "../api/axiosInstance";

export default function EventUpdate() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [formData, setFormData] = useState({
    title: "",
    startTime: "",
    endTime: "",
    status: "",
  });

  useEffect(() => {
    const loadEvent = async () => {
      const res = await axios.get("/events/me"); // fetch all events
      const event = res.data.find((e) => e.id === parseInt(id));
      if (event) {
        setFormData({
          title: event.title,
          startTime: event.startTime.slice(0,16),
          endTime: event.endTime.slice(0,16),
          status: event.status,
        });
      }
    };
    loadEvent();
  }, [id]);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData({...formData, [name]: value});
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      await axios.put(`/events/${id}`, {
        ...formData,
        startTime: new Date(formData.startTime).toISOString(),
        endTime: new Date(formData.endTime).toISOString(),
      });
      alert("Event updated!");
      navigate("/");
    } catch (err) {
      console.error(err);
      alert("Failed to update event.");
    }
  };

  return (
    <div className="event-container">
      <h2 className="event-heading">Update Event</h2>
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

        <button type="submit">Update Event</button>
      </form>
    </div>
  );
}

