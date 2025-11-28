// src/components/PageTransition.js
import { useEffect, useState } from "react";

const PageTransition = ({ children }) => {
  const [mounted, setMounted] = useState(false);
  useEffect(() => {
    setMounted(true);
  }, []);
  return (
    <div
      className={mounted ? "page-enter-active" : "page-enter"}
      style={{
        height: "100vh",
        overflow: "auto", // Allow scrolling within the fixed viewport
      }}
    >
      {children}
    </div>
  );
};

export default PageTransition;
