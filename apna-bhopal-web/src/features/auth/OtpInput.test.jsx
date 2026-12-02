import { useState } from "react";
import { fireEvent, render, screen } from "@testing-library/react";
import { OtpInput } from "./OtpInput";

function Harness({ onComplete }) {
  const [v, setV] = useState("");
  return (
    <>
      <OtpInput value={v} onChange={setV} onComplete={onComplete} />
      <output data-testid="value">{v}</output>
    </>
  );
}

const boxes = () => screen.getAllByRole("textbox");

describe("OtpInput", () => {
  it("shows 6 boxes and focuses the first one", () => {
    render(<Harness />);
    expect(boxes()).toHaveLength(6);
    expect(boxes()[0]).toHaveFocus();
  });

  it("moves to the next box after a digit and ignores letters", () => {
    render(<Harness />);
    fireEvent.change(boxes()[0], { target: { value: "4" } });
    expect(boxes()[1]).toHaveFocus();
    fireEvent.change(boxes()[1], { target: { value: "x" } });
    expect(screen.getByTestId("value")).toHaveTextContent(/^4$/);
  });

  it("fills all boxes on paste and reports the complete code", () => {
    const onComplete = vi.fn();
    render(<Harness onComplete={onComplete} />);
    fireEvent.paste(boxes()[0], { clipboardData: { getData: () => "123456" } });
    expect(screen.getByTestId("value")).toHaveTextContent("123456");
    expect(onComplete).toHaveBeenCalledWith("123456");
  });
});
