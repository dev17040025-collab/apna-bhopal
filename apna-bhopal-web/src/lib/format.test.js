import { categoryLabel, EMAIL_RE, loginIdBody, MOBILE_RE, whatsappLink } from "./format";

describe("login id helpers", () => {
  it("sends an email (lower-cased) when the id looks like an email", () => {
    expect(loginIdBody("  Ravi@Gmail.com ")).toEqual({ email: "ravi@gmail.com" });
  });

  it("sends a mobile when the id is 10 digits", () => {
    expect(loginIdBody("9876543210")).toEqual({ mobile: "9876543210" });
  });

  it("accepts only Indian mobile numbers starting with 6-9", () => {
    expect(MOBILE_RE.test("9876543210")).toBe(true);
    expect(MOBILE_RE.test("1234567890")).toBe(false);
    expect(MOBILE_RE.test("98765")).toBe(false);
  });

  it("rejects emails without a proper domain", () => {
    expect(EMAIL_RE.test("a@b.com")).toBe(true);
    expect(EMAIL_RE.test("a@b")).toBe(false);
    expect(EMAIL_RE.test("not-an-email")).toBe(false);
  });
});

describe("display helpers", () => {
  it("falls back to the custom category, then to Other", () => {
    expect(categoryLabel({ category: "Food", customCategory: null })).toBe("Food");
    expect(categoryLabel({ category: null, customCategory: "Pet Shop" })).toBe("Pet Shop");
    expect(categoryLabel({ category: null, customCategory: null })).toBe("Other");
  });

  it("builds a WhatsApp link with the +91 prefix and encoded text", () => {
    expect(whatsappLink("9876543210", "Namaste ji")).toBe("https://wa.me/919876543210?text=Namaste%20ji");
  });
});
