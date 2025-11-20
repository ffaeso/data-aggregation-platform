import{r,j as e,ay as m,B as i,V as l,C as d}from"./index-Car17Gcm.js";import{E as c}from"./editor-DGBBmzLs.js";import{M as u}from"./markdown-cb7Z-pD4.js";import{C as h}from"./component-layout-Dteuvjx3.js";import"./styles-klqT_Tq3.js";import{F as x}from"./FormControlLabel-VkH-mksc.js";import"./index-U7_4jWCn.js";import"./index-1ecSY7cy.js";import"./index-D_83qKCV.js";import"./with-selector-CebpRDKY.js";import"./TextField-BsQO6kwp.js";import"./Stack-nommMDpX.js";import"./debounce-D0Dr7phT.js";import"./html-to-markdown-AEhmV38m.js";import"./image-DlJbul2q.js";import"./orderBy-BP_idRMj.js";import"./Autocomplete-DCMGQUXT.js";import"./Chip-BUG3txtY.js";import"./Card-hUbZU6Ax.js";import"./CardHeader-Dq_K3cy4.js";import"./CardContent-pV6p1-vC.js";const g=`
<pre><code class="language-javascript">for (var i=1; i &#x3C;= 20; i++) {
  if (i % 15 == 0)
    return "FizzBuzz"
  else if (i % 3 == 0)
    return "Fizz"
  else if (i % 5 == 0)
    return "Buzz"
  else
    return i
  }</code></pre>
`,f=`
<h4>This is Heading 4</h4>
<p>
  <strong>Lorem Ipsum</strong> is simply <em>dummy</em> text of the <u>printing</u> and <s>typesetting</s> industry. Lorem Ipsum has been the <a target="_blank" rel="noopener noreferrer nofollow" class="minimal__editor__content__link" href="https://www.google.com/">industry's</a> standard dummy text ever since the 1500s, when an <strong>
    <span style="text-transform: uppercase;">unknown</span>
  </strong> printer took a <span style="text-transform: capitalize;">galley</span> of type and scrambled it to make a type specimen book.
</p>
<code>This is code</code>
${g}
`;function y(){const[o,a]=r.useState(!0),[s,n]=r.useState(f),p=r.useCallback(t=>{a(t.target.checked)},[]);return e.jsxs(h,{heroProps:{heading:"Editor",moreLinks:["https://tiptap.dev/docs/editor/introduction"]},containerProps:{maxWidth:!1},children:[e.jsx(x,{control:e.jsx(m,{name:"fullItem",checked:o,onChange:p}),label:"Full item",sx:{mb:3}}),e.jsxs(i,{sx:{rowGap:5,columnGap:3,display:"grid",alignItems:"flex-start",gridTemplateColumns:{xs:"repeat(1, 1fr)",lg:"repeat(2, 1fr)"}},children:[e.jsx(c,{fullItem:o,value:s,onChange:t=>n(t),sx:{maxHeight:720}}),e.jsxs(l,{variant:"outlined",sx:{borderRadius:2,bgcolor:"background.neutral"},children:[e.jsx(i,{sx:[t=>({px:3,py:3.75,typography:"h6",bgcolor:"background.paper",borderTopLeftRadius:"inherit",borderTopRightRadius:"inherit",borderBottom:`1px solid ${t.palette.divider}`})],children:"Preview"}),e.jsx(u,{children:s,sx:{px:3}})]})]})]})}const b={title:`Editor | Components - ${d.appName}`};function N(){return e.jsxs(e.Fragment,{children:[e.jsx("title",{children:b.title}),e.jsx(y,{})]})}export{N as default};
