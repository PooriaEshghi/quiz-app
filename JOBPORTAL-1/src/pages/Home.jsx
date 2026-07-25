import Auth from "../components/Auth";
import { useState, useEffect } from "react";
import { getToken } from "../api/auth";

const Home = () => {
  const [token, setToken] = useState(null);
  useEffect(() => {
    const getExistToken = async () => {
     const token = await getToken();
     setToken(token);
    };
    getExistToken();
  }, []);

  return (
    <div>
      <h1>Welcome to the Job Portal</h1>
      <p>Find your dream job or connect with talented students!</p>
      {!token && <Auth />}
    </div>
  );
};

export default Home;